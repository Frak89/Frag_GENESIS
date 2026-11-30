package genesis;
import android.app.*;
import android.content.*;
import android.os.*;
import android.util.AtomicFile;
import java.io.*;
public final class GenesisService extends Service {
 public static final Object LOCK=new Object();public static Lake lake;public static String error="";public static volatile long manual=-1;public static volatile double thrust,turn,vertical;public static GenesisService active;
 private Handler h;private HandlerThread simulation;public static volatile double actualDaysPerSecond;private double measureSeconds,measureDays;private volatile boolean stopping;private AtomicFile save;private int steps;private long lastTime;private PowerManager.WakeLock wake;
 public static final String CHANNEL="genesis_world";
 @Override public void onCreate(){super.onCreate();active=this;save=new AtomicFile(new File(getFilesDir(),"world-v2.bin"));
  synchronized(LOCK){error="";lake=null;if(save.getBaseFile().exists()||new File(save.getBaseFile()+".bak").exists()){try(ObjectInputStream in=new ObjectInputStream(save.openRead())){lake=(Lake)in.readObject();}catch(Exception e){error="Salvataggio non leggibile: "+e.getMessage();}}}
  NotificationManager nm=getSystemService(NotificationManager.class);nm.createNotificationChannel(new NotificationChannel(CHANNEL,"GENESIS ecosfera",NotificationManager.IMPORTANCE_LOW));
  wake=getSystemService(PowerManager.class).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"genesis:world");wake.setReferenceCounted(false);
  simulation=new HandlerThread("GENESIS-simulation");simulation.start();h=new Handler(simulation.getLooper());lastTime=SystemClock.elapsedRealtime();h.post(loop);
 }
 Notification notice(){Intent launch=new Intent(this,GenesisActivity.class);PendingIntent open=PendingIntent.getActivity(this,0,launch,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
  Intent stop=new Intent(this,GenesisService.class).setAction("STOP");PendingIntent end=PendingIntent.getService(this,1,stop,PendingIntent.FLAG_IMMUTABLE);
  return new Notification.Builder(this,CHANNEL).setSmallIcon(android.R.drawable.ic_menu_compass).setContentTitle("Fråg GENESIS").setContentText(lake==null?"Configurazione iniziale":lake.report()).setContentIntent(open).addAction(new Notification.Action.Builder(android.R.drawable.ic_media_pause,"Salva e ferma",end).build()).setOngoing(true).build();}
 @Override public int onStartCommand(Intent i,int flags,int id){startForeground(11,notice());if(i!=null&&"STOP".equals(i.getAction())){checkpoint();stopSelf();return START_NOT_STICKY;}return START_STICKY;}
 private final Runnable loop=new Runnable(){public void run(){synchronized(LOCK){if(stopping)return;boolean run=lake!=null&&!lake.paused;if(run&&!wake.isHeld())wake.acquire(600000);if(!run&&wake.isHeld())wake.release();long now=SystemClock.elapsedRealtime();double dt=Math.min(.25,Math.max(0,(now-lastTime)/1000.0));lastTime=now;if(run){lake.manualVertical=vertical;double achieved=lake.advanceBudget(dt,manual,thrust,turn,512,18000000L);measureSeconds+=dt;measureDays+=achieved;if(measureSeconds>=1){actualDaysPerSecond=measureDays/measureSeconds;measureSeconds=measureDays=0;}}else{actualDaysPerSecond=0;measureSeconds=measureDays=0;}if(lake!=null&&++steps%400==0){checkpoint();getSystemService(NotificationManager.class).notify(11,notice());}}if(!stopping)h.postDelayed(this,25);}};
 public void checkpoint(){synchronized(LOCK){if(lake==null)return;FileOutputStream f=null;try{f=save.startWrite();ObjectOutputStream out=new ObjectOutputStream(f);out.writeObject(lake);out.flush();save.finishWrite(f);}catch(Exception e){if(f!=null)save.failWrite(f);error="Errore salvataggio: "+e.getMessage();}}}
 @Override public IBinder onBind(Intent i){return null;}
 @Override public void onDestroy(){stopping=true;h.removeCallbacks(loop);simulation.quitSafely();synchronized(LOCK){if(wake!=null&&wake.isHeld())wake.release();checkpoint();}active=null;super.onDestroy();}
}
