package org.example.entities;
import java.time.*;
/** Admission: componente de Código Vital. */
public class Admission implements java.io.Serializable {
    private static final long serialVersionUID=1L;
    private final LocalDateTime date;
    private final String reason;
    private final int level;
    private LocalDateTime attended;
    private Long simulatedMinutes;
    private transient long started;
    private void startClock() {
        if (simulatedMinutes == null) simulatedMinutes = Math.min(60, Math.max(0, Duration.between(date, attended == null ? LocalDateTime.now() : attended).toMinutes()));
        if (started == 0) started = System.nanoTime();
    }
    private void writeObject(java.io.ObjectOutputStream out) throws java.io.IOException {
        long now = System.nanoTime();
        startClock();
        if (attended == null) {
            long elapsed = java.util.concurrent.TimeUnit.NANOSECONDS.toMinutes(now-started);
            if(elapsed > 0) { simulatedMinutes += elapsed; started += java.util.concurrent.TimeUnit.MINUTES.toNanos(elapsed); }
        }
        out.defaultWriteObject();
    }
    public Admission(String r,int l) { this(r,l,LocalDateTime.now()); }
    public Admission(String r,int l,LocalDateTime d) {
        if(r.isBlank()||l<1||l>5)throw new IllegalArgumentException("Motivo y nivel requeridos");
        reason=r;
        level=l;
        date=d;
        simulatedMinutes=Math.max(0,Duration.between(d,LocalDateTime.now()).toMinutes());
        started=System.nanoTime();
    } public LocalDateTime getDate() {
        return date;
    } public String getReason() {
        return reason;
    } public int getLevel() {
        return level;
    } public boolean isAttended() {
        return attended!=null;
    } public LocalDateTime getAttended() {
        return attended;
    } public void attend() {
        if(attended==null){ simulatedMinutes=getWaiting(); attended=LocalDateTime.now(); }
    } public long getWaiting() {
        startClock();
        return simulatedMinutes + (attended == null ? java.util.concurrent.TimeUnit.NANOSECONDS.toMinutes(System.nanoTime()-started) : 0);
    }
}
