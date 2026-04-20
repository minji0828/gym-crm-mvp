package com.gymcrm.api.common.tenant;

public class RequestTenantProvider implements TenantProvider {

    @Override
    public String getCurrentTenantId() {
        return TenantContext.get();
    }
}
