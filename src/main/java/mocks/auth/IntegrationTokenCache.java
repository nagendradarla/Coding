package mocks.auth;

import java.util.concurrent.*;
import java.util.logging.Logger;

// SYMPTOMS TO FIX
// (a) 401s about an hour after startup, until restart
// (b) bursts of 50+ token requests per second -> vendor rate-limits us
// (c) SECURITY: tenant B's actions used tenant A's token
// (d) NullPointerExceptions far from this class when the vendor's auth is down
// (e) security review flagged the logs
// Many playbook worker threads call getToken() at the same time.

public class IntegrationTokenCache {
  private static final Logger LOG = Logger.getLogger("IntegrationTokenCache");

  private record TenantKey(String tenantId, String integrationId) {}

  public static class TokenResponse {
    public String accessToken;
    public long expiresIn; // seconds, as returned by the vendor's OAuth server

    public TokenResponse(String accessToken, long expiresIn) {
      this.accessToken = accessToken;
      this.expiresIn = expiresIn;
    }
  }

  public interface OAuthClient {
    // Calls the vendor's token endpoint (client-credentials grant). Slow: ~300 ms.
    TokenResponse fetchToken(String tenantId, String integrationId) throws Exception;
  }

  private static class CachedToken {
    String accessToken;
    long expiresAt;
  }

  private ConcurrentHashMap<TenantKey, CachedToken> cache = new ConcurrentHashMap<>();
  private ConcurrentHashMap<TenantKey, Object> locks = new ConcurrentHashMap<>();
  private OAuthClient client;
  private static final long TOKEN_TOLERANCE_MS = 5000;

  public IntegrationTokenCache(OAuthClient client) {
    this.client = client;
  }

  private boolean isValid(CachedToken token) {
    return token != null && System.currentTimeMillis() < token.expiresAt;
  }

  // Called concurrently by playbook worker threads before every vendor API call.
  public String getToken(String tenantId, String integrationId) {
    TenantKey tenantKey = new TenantKey(tenantId, integrationId);
    CachedToken cached = cache.get(tenantKey);
    long now = System.currentTimeMillis();

    if (isValid(cached)) {
      return cached.accessToken;
    }

    Object lock = locks.computeIfAbsent(tenantKey, k -> new Object());
    synchronized (lock) {
      try {
        cached = cache.get(tenantKey);
        if (isValid(cached)) return cached.accessToken;
        TokenResponse resp = client.fetchToken(tenantId, integrationId);
        CachedToken t = new CachedToken();
        t.accessToken = resp.accessToken;
		  now = System.currentTimeMillis();
        t.expiresAt = now + (resp.expiresIn * 1000) - TOKEN_TOLERANCE_MS;
        cache.put(tenantKey, t);
        LOG.info(
            "Refreshed token for tenant = " + tenantId + " and integration = " + integrationId);
        return t.accessToken;
      } catch (Exception e) {
        LOG.warning(
            "Token refresh failed for tenant = "
                + tenantId
                + " and integration = "
                + integrationId);
        throw new TokenUnavaiableException("Token refresh failed for tenant = "
          + tenantId
          + " and integration = "
          + integrationId, e);
      }
    }
  }

  public static class TokenUnavaiableException extends RuntimeException {
    public TokenUnavaiableException(String msg, Exception ex) {
      super(msg, ex);
    }
  }
}
