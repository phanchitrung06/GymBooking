package test.gymbooking.Redis;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import test.gymbooking.dto.UserDto;

import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class UserPageRedisSerializerTest {

    @Test
    void roundTripsPageContentMetadataAndSort() {
        var serializer = new RedisConfig.UserPageRedisSerializer(new ObjectMapper());
        var pageable = PageRequest.of(
                1,
                5,
                Sort.by(Sort.Order.desc("name").ignoreCase().with(Sort.NullHandling.NULLS_LAST)));
        UserDto user = new UserDto(12, "Test User", "user@example.com", new Date(0), "USER");
        Page<UserDto> source = new PageImpl<>(List.of(user), pageable, 12);

        Object restoredValue = serializer.deserialize(serializer.serialize(source));

        assertThat(restoredValue).isInstanceOf(Page.class);
        Page<?> restored = (Page<?>) restoredValue;
        assertThat(restored.getContent()).hasSize(1);
        assertThat(restored.getContent().get(0)).isEqualTo(user);
        assertThat(restored.getNumber()).isEqualTo(1);
        assertThat(restored.getSize()).isEqualTo(5);
        assertThat(restored.getTotalElements()).isEqualTo(12);
        assertThat(restored.getSort()).isEqualTo(pageable.getSort());
    }
}
