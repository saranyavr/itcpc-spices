/**
 * Shared technical code: security (JWT), config, exception handling, ApiResponse.
 * OPEN module: every other module may use anything inside it.
 */
@ApplicationModule(displayName = "Common", type = ApplicationModule.Type.OPEN)
package com.itcpc.spices.common;

import org.springframework.modulith.ApplicationModule;
