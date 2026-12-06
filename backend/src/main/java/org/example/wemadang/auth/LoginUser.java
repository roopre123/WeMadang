package org.example.wemadang.auth;

import java.io.Serializable;

public record LoginUser(Long streamerId,
                        String channelName) implements Serializable {
}
