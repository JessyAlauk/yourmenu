package br.com.yourmenu.order.core.domain;

import java.util.UUID;

public record Establishment(UUID establishmentId, String slug, String publicName) {
    public static final String SLUG_PATTERN = "[a-z0-9]+(?:-[a-z0-9]+)*";
}
