package id.mangkal.vendor;

import id.mangkal.auth.MangkalUser;
import id.mangkal.common.ApiException;
import id.mangkal.common.ErrorCode;
import java.util.UUID;

final class VendorPrincipal {

    private VendorPrincipal() {}

    static UUID vendorIdOf(MangkalUser user) {
        UUID vendorId = user.vendorId();
        if (vendorId == null) {
            throw new ApiException(ErrorCode.FORBIDDEN);
        }
        return vendorId;
    }
}
