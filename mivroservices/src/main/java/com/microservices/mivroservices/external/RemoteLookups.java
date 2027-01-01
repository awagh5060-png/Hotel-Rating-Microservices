package com.microservices.mivroservices.external;

import com.microservices.mivroservices.dto.HotelView;
import com.microservices.mivroservices.dto.RatingView;
import com.microservices.mivroservices.external.services.HotelService;
import com.microservices.mivroservices.external.services.RatingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.stereotype.Component;

import java.util.*;

/** Every remote call goes through its own circuit breaker, so one failing service degrades only its own data. */
@Component
public class RemoteLookups {

    private static final Logger log = LoggerFactory.getLogger(RemoteLookups.class);
    private static final int BATCH_SIZE = 100;

    private final RatingService ratingService;
    private final HotelService hotelService;
    private final CircuitBreakerFactory<?, ?> breakers;

    public RemoteLookups(RatingService ratingService, HotelService hotelService,
                         CircuitBreakerFactory<?, ?> breakers) {
        this.ratingService = ratingService;
        this.hotelService = hotelService;
        this.breakers = breakers;
    }

    /** Empty Optional means the rating service is unavailable, which is not the same as "no ratings". */
    public Optional<List<RatingView>> ratingsOf(Long userId) {
        return breakers.create("ratingService").run(
                () -> Optional.of(Objects.requireNonNullElse(ratingService.getAllRating(userId), List.of())),
                failure -> {
                    log.warn("Ratings unavailable for user {}: {}", userId, failure.toString());
                    return Optional.empty();
                });
    }

    /** Hotels keyed by id. Unknown or unreachable hotels are simply absent. */
    public Map<Long, HotelView> hotelsById(Collection<Long> ids) {
        List<Long> distinct = ids.stream().filter(Objects::nonNull).distinct().toList();
        Map<Long, HotelView> found = new HashMap<>();
        for (int from = 0; from < distinct.size(); from += BATCH_SIZE) {
            List<Long> batch = distinct.subList(from, Math.min(from + BATCH_SIZE, distinct.size()));
            List<HotelView> hotels = breakers.create("hotelService").run(
                    () -> hotelService.getHotels(batch),
                    failure -> {
                        log.warn("Hotel details unavailable for {}: {}", batch, failure.toString());
                        return List.of();
                    });
            hotels.forEach(h -> found.put(h.hotel_id(), h));
        }
        return found;
    }
}
