package test.gymbooking.Redis;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.SerializationException;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import test.gymbooking.dto.UserDto;

import java.io.IOException;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Configuration
@EnableCaching
public class RedisConfig {
    @Bean
    public RedisSerializer<Object> userPageRedisSerializer(ObjectMapper objectMapper) {
        return new UserPageRedisSerializer(objectMapper);
    }

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);

        // Key dùng String
        template.setKeySerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());

        // Value dùng RedisSerializer.json() -> Chuẩn mới nhất của Spring Boot 3+
        RedisSerializer<Object> jsonSerializer = RedisSerializer.json();

        template.setValueSerializer(jsonSerializer);
        template.setHashValueSerializer(jsonSerializer);

        template.afterPropertiesSet();
        return template;
    }

    @Bean
    public StringRedisTemplate stringRedisTemplate(RedisConnectionFactory redisConnectionFactory) {
        return new StringRedisTemplate(redisConnectionFactory);
    }

    @Bean
    public RedisCacheManager cacheManager(
            RedisConnectionFactory connectionFactory,
            RedisSerializer<Object> userPageRedisSerializer) {
        RedisCacheWriter cacheWriter = RedisCacheWriter.nonLockingRedisCacheWriter(connectionFactory);

        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(10))
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(RedisSerializer.json()));

        Map<String, RedisCacheConfiguration> cacheConfigurations = new HashMap<>();
        cacheConfigurations.put("user", defaultConfig
                .entryTtl(Duration.ofMinutes(10))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(userPageRedisSerializer)));

        return RedisCacheManager.builder(cacheWriter)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(cacheConfigurations)
                .build();
    }

    public static final class UserPageRedisSerializer implements RedisSerializer<Object> {
        private final ObjectMapper objectMapper;

        public UserPageRedisSerializer(ObjectMapper objectMapper) {
            this.objectMapper = objectMapper;
        }

        @Override
        public byte[] serialize(Object value) throws SerializationException {
            if (value == null) {
                return null;
            }
            if (!(value instanceof Page<?> page)) {
                throw new SerializationException("The user cache only supports Page values");
            }

            try {
                List<UserDto> content = page.getContent().stream()
                        .map(UserDto.class::cast)
                        .toList();
                List<CachedSortOrder> sortOrders = page.getSort().stream()
                        .map(order -> new CachedSortOrder(
                                order.getProperty(),
                                order.getDirection(),
                                order.isIgnoreCase(),
                                order.getNullHandling()))
                        .toList();
                CachedUserPage cachedPage = new CachedUserPage(
                        content,
                        page.getNumber(),
                        page.getSize(),
                        page.getTotalElements(),
                        sortOrders
                );
                return objectMapper.writeValueAsBytes(cachedPage);
            } catch (JsonProcessingException | ClassCastException exception) {
                throw new SerializationException("Could not serialize the cached user page", exception);
            }
        }

        @Override
        public Object deserialize(byte[] bytes) throws SerializationException {
            if (bytes == null || bytes.length == 0) {
                return null;
            }

            try {
                CachedUserPage cachedPage = objectMapper.readValue(bytes, CachedUserPage.class);
                List<Sort.Order> orders = cachedPage.sortOrders().stream()
                        .map(CachedSortOrder::toOrder)
                        .toList();
                Sort sort = orders.isEmpty() ? Sort.unsorted() : Sort.by(orders);
                PageRequest pageable = PageRequest.of(cachedPage.pageNumber(), cachedPage.pageSize(), sort);
                return new PageImpl<>(cachedPage.content(), pageable, cachedPage.totalElements());
            } catch (IOException | IllegalArgumentException exception) {
                throw new SerializationException("Could not deserialize the cached user page", exception);
            }
        }
    }

    public record CachedUserPage(
            List<UserDto> content,
            int pageNumber,
            int pageSize,
            long totalElements,
            List<CachedSortOrder> sortOrders) {
    }

    public record CachedSortOrder(
            String property,
            Sort.Direction direction,
            boolean ignoreCase,
            Sort.NullHandling nullHandling) {

        private Sort.Order toOrder() {
            Sort.Order order = new Sort.Order(direction, property).with(nullHandling);
            return ignoreCase ? order.ignoreCase() : order;
        }
    }
}