package mocks.warroom;

import java.util.*;
import java.util.concurrent.*;
import java.util.logging.Level;
import java.util.logging.Logger;

// SYMPTOMS TO FIX
// (a) SECURITY: analysts saw another company's task updates (incident numbers are per tenant)
// (b) one analyst on bad Wi-Fi made updates lag 30+ s for EVERY incident on the platform
// (c) when one browser disconnects, SOME of the others in that War Room stop getting updates
// (d) ConcurrentModificationException + dropped updates when people open/close War Rooms
// (e) memory grows; thousands of closed sessions still referenced
// WebSocket threads call subscribe/unsubscribe; orchestrator threads call publish (~2K/sec).
// You may change method signatures to take a tenant ID.

public class WarRoomBroadcaster {
  private static final Logger LOG = Logger.getLogger(WarRoomBroadcaster.class.getName());
  private record TenantKey(String tenantId, int incidentNumer){}
    private ExecutorService threads;

  public interface Session {
    String userId();
    String tenantId();
    boolean isOpen();
    void send(String message) throws Exception;   // blocking network write to the browser
  }
    public WarRoomBroadcaster(int noOfThreads) {
        this.threads = Executors.newFixedThreadPool(noOfThreads);
    }

    private final ConcurrentHashMap<TenantKey, Set<Session>> subscribers = new ConcurrentHashMap<TenantKey, Set<Session>>();

  // Called from WebSocket threads when an analyst opens an incident's War Room.
  public void subscribe(int incidentNumber, Session session) {
    TenantKey tenantKey = new TenantKey(session.tenantId(), incidentNumber);
    subscribers.computeIfAbsent(tenantKey, k -> new CopyOnWriteArraySet<>()).add(session);
  }

  // Called from WebSocket threads when the browser tab closes normally.
  public void unsubscribe(int incidentNumber, Session session) {
      TenantKey tenantKey = new TenantKey(session.tenantId(), incidentNumber);
    remove(tenantKey, session);
  }

  // Called by orchestrator threads for every task update (~2K/sec across all incidents).
  public void publish(String tenantId, int incidentNumber, String event) {
      TenantKey tenantKey = new TenantKey(tenantId, incidentNumber);
    Set<Session> set = subscribers.get(tenantKey);
    if (set == null) return;
      for (Session s : set) {
        if (s.isOpen()) {
            threads.submit(() -> {
                try {
                    s.send(event);
                } catch (Exception e) {
                    remove(tenantKey, s);
                    //throw new RuntimeException(e);
                    LOG.log(Level.SEVERE, "Send message failed for tenant = " + s.tenantId());
                }
            });
        } else {
            remove(tenantKey, s);
        }
      }
  }

  private void remove(TenantKey key, Session s) {
      subscribers.computeIfPresent(key, (k, set) -> {set.remove(s); return set.isEmpty() ? null : set;});
  }
}

