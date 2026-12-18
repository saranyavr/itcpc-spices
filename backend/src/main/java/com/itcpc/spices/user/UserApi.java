package com.itcpc.spices.user;

import java.util.Optional;

/** Public API of the user module. Other modules must use this instead of touching user internals. */
public interface UserApi {

    Optional<Long> findUserIdByUsername(String username);

    /** True for sellers: role OWNER, or a TRADER registered as SELLER or BOTH. */
    boolean isSeller(String username);
}
