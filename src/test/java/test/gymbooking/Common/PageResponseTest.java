package test.gymbooking.Common;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PageResponseTest {

    @Test
    void includesPageContentAndMetadata() {
        var source = new PageImpl<>(
                List.of("item-2"),
                PageRequest.of(1, 2, Sort.by("id")),
                3
        );

        var response = PageResponse.from(source);

        assertThat(response.content()).containsExactly("item-2");
        assertThat(response.page()).isEqualTo(1);
        assertThat(response.size()).isEqualTo(2);
        assertThat(response.totalElements()).isEqualTo(3);
        assertThat(response.totalPages()).isEqualTo(2);
        assertThat(response.first()).isFalse();
        assertThat(response.last()).isTrue();
    }

    @Test
    void handlesAnEmptyFirstPage() {
        var emptyPage = new PageImpl<String>(List.of(), PageRequest.of(0, 10), 0);
        var response = PageResponse.from(emptyPage);

        assertThat(response.content()).isEmpty();
        assertThat(response.totalElements()).isZero();
        assertThat(response.totalPages()).isZero();
        assertThat(response.first()).isTrue();
        assertThat(response.last()).isTrue();
    }
}
