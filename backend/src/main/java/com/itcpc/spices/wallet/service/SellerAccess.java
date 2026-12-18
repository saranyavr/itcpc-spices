package com.itcpc.spices.wallet.service;

import com.itcpc.spices.user.UserApi;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/** Used in @PreAuthorize: wallet screens and APIs are for sellers only. */
@Component("sellerAccess")
public class SellerAccess {

    private final UserApi userApi;

    public SellerAccess(UserApi userApi) {
        this.userApi = userApi;
    }

    public boolean isSeller(Authentication authentication) {
        return authentication != null && authentication.isAuthenticated()
                && userApi.isSeller(authentication.getName());
    }
}
