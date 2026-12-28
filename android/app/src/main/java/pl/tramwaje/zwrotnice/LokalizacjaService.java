package pl.tramwaje.zwrotnice;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Build;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;

public class LokalizacjaService extends Service implements LocationListener {
    private static final String KANAL = "nawigacja";
    private static final int ID = 1;
    private LocationManager lm;
    private PowerManager.WakeLock wl;
    private boolean nasluchuje = false;

    @Override
    public void onCreate() {
        super.onCreate();
        utworzKanal();
        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
        wl = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Zwrotnice:nawigacja");
        wl.setReferenceCounted(false);
    }

    private void utworzKanal() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager nm = getSystemService(NotificationManager.class);
            NotificationChannel ch = new NotificationChannel(KANAL, "Nawigacja w tle", NotificationManager.IMPORTANCE_LOW);
            ch.setDescription("GPS i komunikaty głosowe przy zgaszonym ekranie");
            ch.setShowBadge(false);
            nm.createNotificationChannel(ch);
        }
    }

    private Notification notyfikacja() {
        Intent otworz = new Intent(this, MainActivity.class);
        otworz.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        int flagi = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flagi |= PendingIntent.FLAG_IMMUTABLE;
        PendingIntent pi = PendingIntent.getActivity(this, 0, otworz, flagi);
        Notification.Builder b = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? new Notification.Builder(this, KANAL)
                : new Notification.Builder(this);
        b.setSmallIcon(android.R.drawable.ic_menu_mylocation)
                .setContentTitle("Zwrotnice — nawigacja w tle")
                .setContentText("GPS i głos działają także po zgaszeniu ekranu")
                .setContentIntent(pi)
                .setOngoing(true)
                .setCategory(Notification.CATEGORY_SERVICE);
        return b.build();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                startForeground(ID, notyfikacja(), ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION);
            } else {
                startForeground(ID, notyfikacja());
            }
        } catch (Exception e) {
            stopSelf();
            return START_NOT_STICKY;
        }
        if (!wl.isHeld()) wl.acquire();
        if (lm == null) lm = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        if (!nasluchuje && lm != null) {
            nasluchuje = true;
            for (String p : new String[]{LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER}) {
                try {
                    if (lm.isProviderEnabled(p)) {
                        lm.requestLocationUpdates(p, 1000L, 0f, this, Looper.getMainLooper());
                    }
                } catch (SecurityException | IllegalArgumentException ignored) {}
            }
            for (String p : new String[]{LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER}) {
                try {
                    Location ost = lm.getLastKnownLocation(p);
                    if (ost != null) {
                        MainActivity.wyslijGps(ost);
                        break;
                    }
                } catch (SecurityException | IllegalArgumentException ignored) {}
            }
        }
        return START_NOT_STICKY;
    }

    @Override
    public void onLocationChanged(Location location) {
        MainActivity.wyslijGps(location);
    }

    @Override
    public void onDestroy() {
        if (lm != null && nasluchuje) {
            try {
                lm.removeUpdates(this);
            } catch (Exception ignored) {}
        }
        nasluchuje = false;
        if (wl != null && wl.isHeld()) wl.release();
        super.onDestroy();
    }

    @Override
    public void onTaskRemoved(Intent rootIntent) {
        stopSelf();
        super.onTaskRemoved(rootIntent);
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
