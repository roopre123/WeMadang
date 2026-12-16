package org.example.wemadang.auth;

import org.springframework.security.core.AuthenticatedPrincipal;

import java.io.Serializable;

public record LoginUser(Long streamerId,
                        String channelName) implements Serializable, AuthenticatedPrincipal {

    @Override
    public String getName() {
        return String.valueOf(streamerId);
    }
}
