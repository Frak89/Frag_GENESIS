package genesis;
import android.app.*;
import android.content.*;
import android.os.*;
import android.opengl.*;
import android.view.*;
import android.widget.*;
import android.graphics.Color;
import java.nio.*;
import java.util.*;
import javax.microedition.khronos.opengles.GL10;
import javax.microedition.khronos.egl.EGLConfig;
public final class GenesisActivity extends Activity {
 final Handler h=new Handler(Looper.getMainLooper()); LinearLayout root; TextView status; Scene world,eye; boolean initialShown=false;
 final Runnable refresh=new Runnable(){public void run(){synchronized(GenesisService.LOCK){Lake l=GenesisService.lake;if(l==null){status.setText(GenesisService.error.isEmpty()?"GENESIS · configurazione":GenesisService.error);if(!initialShown&&GenesisService.active!=null&&GenesisService.error.isEmpty()){initialShown=true;settings(true);}}else{Lake.Organism c=l.selected();status.setText(l.report()+" | "+(c==null?"—":"#"+c.id+" · "+c.n+" N · E "+String.format(Locale.US,"%.1f",c.energy))+" | "+(l.paused?"PAUSA":"RUN"));}}h.postDelayed(this,250);}};
 @Override public void onCreate(Bundle b){super.onCreate(b);
  root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(0xff081a25);
  root.setOnApplyWindowInsetsListener((v,i)->{if(Build.VERSION.SDK_INT>=30){android.graphics.Insets a=i.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());v.setPadding(a.left,a.top,a.right,a.bottom);}else v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i;});
  TextView title=label("FRÅG GENESIS  /  LAGO 3D");root.addView(title);
  world=new Scene(false);eye=new Scene(true);root.addView(world,new LinearLayout.LayoutParams(-1,0,1));root.addView(label("OCCHIO  /  PRIMA PERSONA"));root.addView(eye,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout row=new LinearLayout(this);root.addView(row);button(row,"Soggetti",this::choose);button(row,"Ecosfera",()->settings(false));button(row,"Biologia",this::body);button(row,"Cibo",()->{synchronized(GenesisService.LOCK){Lake l=GenesisService.lake;if(l!=null){Lake.Organism c=l.selected();if(c!=null)for(int j=0;j<5;j++)l.feed(c.x+j%2,c.y+j/2,15);}}});
  LinearLayout ctrl=new LinearLayout(this);root.addView(ctrl);direction(ctrl,"◀",0,-2);direction(ctrl,"▲",1.3,0);direction(ctrl,"▼",-.7,0);direction(ctrl,"▶",0,2);button(ctrl,"AUTO",()->{GenesisService.manual=-1;GenesisService.thrust=GenesisService.turn=0;});button(ctrl,"II / ▶",()->{synchronized(GenesisService.LOCK){if(GenesisService.lake!=null)GenesisService.lake.paused=!GenesisService.lake.paused;}save();});
  status=label("GENESIS");status.setTextSize(11);root.addView(status);setContentView(root);root.requestApplyInsets();
  if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},19);
  startForegroundService(new Intent(this,GenesisService.class));h.post(refresh);
 }
 TextView label(String t){TextView v=new TextView(this);v.setTextColor(0xffb7e9e9);v.setText(t);v.setTextSize(12);v.setPadding(8,3,8,3);return v;}
 void button(LinearLayout r,String text,Runnable f){Button b=new Button(this);b.setText(text);b.setAllCaps(false);b.setTextSize(10);b.setPadding(0,0,0,0);r.addView(b,new LinearLayout.LayoutParams(0,-2,1));b.setOnClickListener(v->f.run());}
 void direction(LinearLayout r,String text,double thrust,double turn){Button b=new Button(this);b.setText(text);r.addView(b,new LinearLayout.LayoutParams(0,-2,1));b.setOnTouchListener((v,e)->{synchronized(GenesisService.LOCK){Lake l=GenesisService.lake;if(l==null||l.selected()==null)return true;if(e.getAction()==MotionEvent.ACTION_DOWN){GenesisService.manual=l.selectedId;GenesisService.thrust=thrust;GenesisService.turn=turn;}else if(e.getAction()==MotionEvent.ACTION_UP||e.getAction()==MotionEvent.ACTION_CANCEL){GenesisService.thrust=GenesisService.turn=0;v.performClick();}}return true;});}
 void save(){if(GenesisService.active!=null)GenesisService.active.checkpoint();}
 void choose(){synchronized(GenesisService.LOCK){Lake l=GenesisService.lake;if(l==null)return;String[] names=new String[l.population.size()];long[] ids=new long[names.length];for(int i=0;i<names.length;i++){Lake.Organism c=l.population.get(i);ids[i]=c.id;names[i]="#"+c.id+" · Gen "+c.generation+" · "+c.n+" neuroni";}new AlertDialog.Builder(this).setTitle("Seleziona girino").setItems(names,(d,i)->{synchronized(GenesisService.LOCK){l.selectedId=ids[i];GenesisService.manual=-1;}save();}).setNegativeButton("Chiudi",null).show();}}
 interface Apply{void run(double[] v);}
 void form(String title,String[] names,double[] vals,double[] lo,double[] hi,boolean required,Apply apply){
  ScrollView scroll=new ScrollView(this);LinearLayout list=new LinearLayout(this);list.setOrientation(1);list.setPadding(24,12,24,12);scroll.addView(list);EditText[] fields=new EditText[names.length];
  for(int i=0;i<names.length;i++){TextView t=new TextView(this);t.setText(names[i]+" ["+lo[i]+"–"+hi[i]+"]");list.addView(t);EditText e=new EditText(this);e.setSingleLine(true);e.setInputType(8194|4096);e.setText(String.valueOf(vals[i]));list.addView(e);fields[i]=e;}
  AlertDialog.Builder builder=new AlertDialog.Builder(this).setTitle(title).setView(scroll).setPositiveButton("Applica",null);if(!required)builder.setNegativeButton("Annulla",null);AlertDialog dialog=builder.create();dialog.setCancelable(!required);dialog.show();dialog.getButton(-1).setOnClickListener(v->{double[] a=new double[fields.length];for(int i=0;i<a.length;i++){try{a[i]=Double.parseDouble(fields[i].getText().toString().replace(',','.'));if(!Double.isFinite(a[i])||a[i]<lo[i]||a[i]>hi[i])throw new Exception();}catch(Exception ex){fields[i].setError("Valore non valido");return;}}apply.run(a);dialog.dismiss();save();});
 }
 void settings(boolean initial){Lake l=GenesisService.lake;if(l==null&&!initial)return;if(l==null)l=new Lake(System.currentTimeMillis());final Lake a=l;
  form(initial?"Creazione ecosfera · 2 fondatori":"Parametri ecosfera",new String[]{"Secondi reali / giorno virtuale","Ore di luce / 24","Temperatura °C","Ossigeno mg/L","Salinità g/L","pH","Profondità m","Gravità m/s²","Densità kg/m³","Corrente (unità simul.)","Turbolenza (unità simul.)","Luce relativa","Ricrescita relativa"},new double[]{a.daySeconds,a.daylight,a.temperature,a.oxygen,a.salinity,a.ph,a.depth,a.gravity,a.density,a.flow,a.turbulence,a.light,a.regrowth},new double[]{60,1,0,0,0,4,0,1,700,0,0,0,0},new double[]{86400,23,40,20,50,10,200,25,1500,2,2,3,3},initial,v->{synchronized(GenesisService.LOCK){a.daySeconds=v[0];a.daylight=v[1];a.temperature=v[2];a.oxygen=v[3];a.salinity=v[4];a.ph=v[5];a.depth=v[6];a.gravity=v[7];a.density=v[8];a.flow=v[9];a.turbulence=v[10];a.light=v[11];a.regrowth=v[12];GenesisService.lake=a;}if(initial)body();});
 }
 void body(){Lake l=GenesisService.lake;if(l==null)return;Lake.Organism c=l.selected();if(c==null)return;
  form("Biologia #"+c.id+" · E "+String.format(Locale.US,"%.2f",c.energy)+" · danno "+String.format(Locale.US,"%.2f",c.damage),new String[]{"Raggio corporeo (u)","Lunghezza coda (u)","Efficienza digestiva","Tolleranza bar assoluti","Temperatura ottimale °C","Sensibilità occhio","Campo visivo °","Rosso","Verde","Blu","Tonalità corpo"},new double[]{c.radius,c.tail,c.digestion,c.pressureTolerance,c.temperatureOpt,c.eyeGain,c.field,c.red,c.green,c.blue,c.hue},new double[]{.3,.8,.1,1,0,0,15,0,0,0,0},new double[]{1.5,4,1,30,40,3,140,2,2,2,1},false,v->{synchronized(GenesisService.LOCK){for(Lake.Organism o:l.population){if(o.id!=c.id&&l.tick>0)continue;o.radius=v[0];o.tail=v[1];o.digestion=v[2];o.pressureTolerance=v[3];o.temperatureOpt=v[4];o.eyeGain=v[5];o.field=v[6];o.red=v[7];o.green=v[8];o.blue=v[9];o.hue=v[10];}}});
 }
 @Override protected void onResume(){super.onResume();if(world!=null){world.onResume();eye.onResume();}}
 @Override protected void onPause(){super.onPause();GenesisService.manual=-1;GenesisService.thrust=GenesisService.turn=0;save();world.onPause();eye.onPause();}
 @Override protected void onDestroy(){h.removeCallbacks(refresh);super.onDestroy();}
 class Scene extends GLSurfaceView implements GLSurfaceView.Renderer{
  final boolean first;volatile float yaw=.6f,pitch=.65f;float downX,downY;int width,height;FloatBuffer mesh,floor;int vertexCount;
  Scene(boolean first){super(GenesisActivity.this);this.first=first;setEGLContextClientVersion(1);setEGLConfigChooser(8,8,8,0,16,0);setRenderer(this);setRenderMode(RENDERMODE_CONTINUOUSLY);}
  FloatBuffer buf(float[] a){FloatBuffer f=ByteBuffer.allocateDirect(a.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer();f.put(a).position(0);return f;}
  public void onSurfaceCreated(GL10 gl,EGLConfig config){ArrayList<Float> v=new ArrayList<>();int n=10,m=14;for(int i=0;i<n;i++)for(int j=0;j<m;j++){double p=-Math.PI/2+i*Math.PI/n,q=p+Math.PI/n,a=j*2*Math.PI/m,b=a+2*Math.PI/m;point(v,p,a);point(v,q,a);point(v,q,b);point(v,p,a);point(v,q,b);point(v,p,b);}float[] arr=new float[v.size()];for(int i=0;i<arr.length;i++)arr[i]=v.get(i);mesh=buf(arr);vertexCount=arr.length/3;floor=buf(new float[]{0,0,0,48,0,0,48,0,48,0,0,0,48,0,48,0,0,48});gl.glEnable(GL10.GL_DEPTH_TEST);gl.glEnableClientState(GL10.GL_VERTEX_ARRAY);}
  void point(ArrayList<Float> v,double p,double a){v.add((float)(Math.cos(p)*Math.cos(a)));v.add((float)Math.sin(p));v.add((float)(Math.cos(p)*Math.sin(a)));}
  public void onSurfaceChanged(GL10 gl,int w,int h){width=w;height=h;gl.glViewport(0,0,w,h);}
  void color(GL10 gl,int color,float gain,Lake.Organism o){float r=Color.red(color)/255f,g=Color.green(color)/255f,b=Color.blue(color)/255f;if(first&&o!=null){r*=o.red*o.eyeGain;g*=o.green*o.eyeGain;b*=o.blue*o.eyeGain;}gl.glColor4f(Math.min(1,r*gain),Math.min(1,g*gain),Math.min(1,b*gain),1);}
  void ball(GL10 gl,double x,double y,double z,double sx,double sy,double sz,int col,float gain,Lake.Organism o){gl.glPushMatrix();gl.glTranslatef((float)x,(float)y,(float)z);gl.glScalef((float)sx,(float)sy,(float)sz);color(gl,col,gain,o);mesh.position(0);gl.glVertexPointer(3,GL10.GL_FLOAT,0,mesh);gl.glDrawArrays(GL10.GL_TRIANGLES,0,vertexCount);gl.glPopMatrix();}
  public void onDrawFrame(GL10 gl){synchronized(GenesisService.LOCK){Lake l=GenesisService.lake;gl.glClearColor(.025f,.12f,.18f,1);gl.glClear(GL10.GL_COLOR_BUFFER_BIT|GL10.GL_DEPTH_BUFFER_BIT);if(l==null||width==0||height==0)return;Lake.Organism o=l.selected();if(first&&o==null)return;
   gl.glMatrixMode(GL10.GL_PROJECTION);gl.glLoadIdentity();GLU.gluPerspective(gl,first?(float)o.field:48,(float)width/height,.06f,150);gl.glMatrixMode(GL10.GL_MODELVIEW);gl.glLoadIdentity();
   if(first){float x=(float)o.x,z=(float)o.y;GLU.gluLookAt(gl,x,1.3f,z,x+(float)Math.cos(o.heading),1.25f,z+(float)Math.sin(o.heading),0,1,0);}else{float dist=42;GLU.gluLookAt(gl,24+(float)(dist*Math.cos(yaw)*Math.cos(pitch)),(float)(dist*Math.sin(pitch))+5,24+(float)(dist*Math.sin(yaw)*Math.cos(pitch)),24,0,24,0,1,0);}
   float gain=(float)Math.min(1.5,.15+.85*l.sun()*l.light);color(gl,l.floorColor,gain,o);floor.position(0);gl.glVertexPointer(3,GL10.GL_FLOAT,0,floor);gl.glDrawArrays(GL10.GL_TRIANGLES,0,6);
   for(int k=0;k<l.nutrient.length;k+=2){if(l.nutrient[k]<2)continue;double x=k%Lake.SIDE,z=k/Lake.SIDE,s=.09+.025*l.nutrient[k];ball(gl,x,s,z,s*.22,s,s*.22,0xff796144,gain,o);ball(gl,x,s*2,z,s,.22*s,s,0xffbb8757,gain,o);}
   for(Lake.Organism c:l.population){if(first&&c==o)continue;double rad=c.radius*Math.cbrt(c.mass),x=c.x,z=c.y,head=c.heading;int col=Color.HSVToColor(new float[]{(float)c.hue*360,.65f,.92f});
    gl.glPushMatrix();gl.glTranslatef((float)x,1,(float)z);gl.glRotatef((float)-Math.toDegrees(head),0,1,0);ball(gl,0,0,0,rad*1.35,rad*.8,rad,col,gain,o);ball(gl,rad*.85,rad*.25,0,rad*.28,rad*.28,rad*.28,0xff050d15,gain,o);
    double tx=-rad, tz=0,seg=c.tail/10;for(int j=1;j<=10;j++){double bend=.55*Math.sin(c.phase-j*.63)*j/10;tx-=Math.cos(bend)*seg;tz+=Math.sin(bend)*seg;double s=rad*(.45*(1-j/11.0)+.07);ball(gl,tx,0,tz,s*1.7,s,s*.75,col,gain,o);}gl.glPopMatrix();
    if(!first&&c==o)ball(gl,x,2.1,z,.16,.16,.16,0xffffdc6a,1,o);
   }
  }}
  @Override public boolean onTouchEvent(android.view.MotionEvent e){if(first)return false;if(e.getAction()==MotionEvent.ACTION_DOWN){downX=e.getX();downY=e.getY();return true;}if(e.getAction()==MotionEvent.ACTION_MOVE){yaw+=(e.getX()-downX)*.009f;pitch=Math.max(.15f,Math.min(1.3f,pitch+(e.getY()-downY)*.008f));downX=e.getX();downY=e.getY();return true;}return true;}
 }
}
