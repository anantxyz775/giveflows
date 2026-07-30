package com.giveflow.dto.response;

import com.giveflow.entity.Ngo;
import lombok.Builder;

import java.math.BigDecimal;

/**
 * Public view of an NGO. Field names (goal, raised, emoji, color, cause, tagline)
 * are chosen to match the existing GiveFlow frontend's renderNGOCard() exactly.
 */
@Builder
public record NgoResponse(
        Long id,
        String name,
        String category,
        String cause,
        String description,
        String tagline,
        String city,
        String emoji,
        String color,
        BigDecimal goal,
        BigDecimal raised,
        String sec80gCode
) {
    public static NgoResponse fromEntity(Ngo ngo) {
        return NgoResponse.builder()
                .id(ngo.getId())
                .name(ngo.getName())
                .category(ngo.getCategory())
                .cause(ngo.getCause())
                .description(ngo.getDescription())
                .tagline(ngo.getTagline())
                .city(ngo.getCity())
                .emoji(ngo.getEmoji())
                .color(ngo.getColor())
                .goal(ngo.getGoalAmount())
                .raised(ngo.getRaisedAmount())
                .sec80gCode(ngo.getSec80gCode())
                .build();
    }
}
