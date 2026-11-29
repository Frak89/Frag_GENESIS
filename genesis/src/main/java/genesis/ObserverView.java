package genesis;
import android.content.Context;
import android.graphics.*;
import android.view.*;
import java.util.*;
public final class ObserverView extends View{
 final long id;final Paint p=new Paint(3);long[] last=new long[0],flash=new long[0];
 public ObserverView(Context c,long id){super(c);this.id=id;}
 Lake.Organism organism(){Lake l=GenesisService.lake;if(l!=null)for(Lake.Organism o:l.population)if(o.id==id)return o;return null;}
 void text(Canvas c,String s,float x,float y){p.setColor(0xffc7eceb);p.setStyle(Paint.Style.FILL);p.setTextSize(10);c.drawText(s,x,y,p);}
 void oval(Canvas c,float x,float y,float rx,float ry,int col){p.setStyle(Paint.Style.FILL);p.setColor(col);c.drawOval(x-rx,y-ry,x+rx,y+ry,p);}
 void line(Canvas c,float x,float y,float xx,float yy,int col,float width){p.setColor(col);p.setStrokeWidth(width);c.drawLine(x,y,xx,yy,p);}
 @Override protected void onDraw(Canvas c){super.onDraw(c);c.drawColor(0xff081c27);c.save();c.scale(getWidth()/320f,getHeight()/620f);synchronized(GenesisService.LOCK){Lake.Organism o=organism();if(o==null){text(c,"Organismo non presente",12,20);c.restore();return;}
 text(c,"SEZIONE CELLULARE · tocca il corpo",12,16);float rx=(float)Math.min(100,50*o.bodyAspect);
 oval(c,160,91,rx,50,0xff146575);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth((float)Math.max(1,o.membraneNm/3));p.setColor(o.membraneIntegrity>.6?0xff72dfd1:0xffff735c);c.drawOval(160-rx,41,160+rx,141,p);p.setStyle(Paint.Style.FILL);
 for(int i=0;i<8;i++){double ang=i*Math.PI/4;float x=160+(float)(rx*.86*Math.cos(ang)),y=91+(float)(43*Math.sin(ang));line(c,160,91,x,y,0xff328b95,1);if(o.touchRegions[i]>.01)oval(c,x,y,4+10*(float)o.touchRegions[i],4+10*(float)o.touchRegions[i],0xffff9855);}
 oval(c,145,73,(float)(rx*o.nucleusFraction),(float)(50*o.nucleusFraction),0xffb49aee);oval(c,177,111,(float)(rx*o.vacuoleFraction),(float)(50*o.vacuoleFraction),0xff73cbf4);oval(c,137,116,(float)(rx*o.energyOrganelleFraction),(float)(50*o.energyOrganelleFraction),0xfff6b963);oval(c,160+rx*.68f,75,(float)(50*o.eyeFraction),(float)(50*o.eyeFraction*(o.lensShape==1?.6:1)),0xff101928);
 float x=160-rx,y=91;for(int i=1;i<=16;i++){float nx=x-2.6f,ny=91+(float)(Math.sin(o.phase-i*.55)*i*.8*o.tailAmplitude);line(c,x,y,nx,ny,0xff59c9c4,2);x=nx;y=ny;}
 text(c,"Nucleo viola · vacuolo blu · energia ambra",12,157);text(c,"Citoscheletro radiale · membrana · flagello",12,171);
 text(c,"OCCHIO: "+(o.eyeType==3?"cieco":o.eyeType==1?"mono":o.eyeType==2?"dicromia":"RGB")+" | lente "+(o.lensShape==1?"ovale":"sferica"),12,191);
 oval(c,52,225,24,o.lensShape==1?13:24,0xff357d91);oval(c,59,225,10,12,0xff101928);
 for(int i=0;i<80;i++){float f=i/79f;int color=Color.HSVToColor(new float[]{f*360,1,1});float r=Color.red(color)*(float)o.red,g=Color.green(color)*(float)o.green,b=Color.blue(color)*(float)o.blue;if(o.eyeType==1)r=g=b=(r+g+b)/3;if(o.eyeType==2)b=0;if(o.eyeType==3)r=g=b=0;double lev=Math.max(1,Math.floor(Math.pow(o.colors,o.eyeType==1?1:o.eyeType==2?.5:1./3))-1);p.setColor(Color.rgb(q(r,lev),q(g,lev),q(b,lev)));c.drawRect(92+i*2.6f,212,95+i*2.6f,237,p);}
 text(c,"FOV "+(int)o.field+"° | palette richiesta "+(int)o.colors,92,251);
 text(c,"CERVELLO · attivazioni / impulsi simulati",12,277);
 if(last.length!=o.n){last=new long[o.n];flash=new long[o.n];}
 float[] xx=new float[o.n],yy=new float[o.n];long now=android.os.SystemClock.uptimeMillis();for(int i=0;i<o.n;i++){double ang=i*2*Math.PI/o.n;xx[i]=160+(float)(105*Math.cos(ang));yy[i]=370+(float)(75*Math.sin(ang));if(o.spikeCount[i]>last[i])flash[i]=now+250;last[i]=o.spikeCount[i];}
 for(int i=0;i<o.n;i++)for(int j=0;j<o.n;j++)if(i!=j){double v=o.r[i][j];line(c,xx[j],yy[j],xx[i],yy[i],v>=0?0xff318a8b:0xff9f5478,(float)(.4+Math.abs(v)*1.6));}
 for(int i=0;i<o.n;i++){int col=flash[i]>now?0xffffda63:o.state[i]>=0?0xff30bfc3:0xff805aab;float radius=o.n>12?7:13;oval(c,xx[i],yy[i],radius,radius,col);text(c,""+(i+1),xx[i]-3,yy[i]+3);}
 text(c,"Giallo: impulso monitorato; sinapsi + turchese / - rosa",12,464);
 String[] names={"Cibo/chimica","Vista sinistra","Vista destra","Luce","Energia","Ossigeno","Pressione","Meccano/audio","Danno","Ritmo"};
 for(int i=0;i<Math.min(10,o.sensors.length);i++){float y0=481+i*12;text(c,names[i],10,y0+8);p.setColor(0xff233a45);c.drawRect(111,y0,296,y0+7,p);p.setColor(0xff42b9bd);c.drawRect(111,y0,111+185*(float)Lake.clamp(o.sensors[i],0,1),y0+7,p);}
 }c.restore();}
 int q(float v,double lev){return (int)Math.round(255*Math.rint(Lake.clamp(v/255,0,1)*lev)/lev);}
 @Override public boolean onTouchEvent(MotionEvent e){if(e.getAction()!=MotionEvent.ACTION_DOWN)return true;float x=e.getX()*320/getWidth(),y=e.getY()*620/getHeight();synchronized(GenesisService.LOCK){Lake.Organism o=organism();if(o!=null&&y>=35&&y<=146){double rx=Math.min(100,50*o.bodyAspect);if(Math.pow((x-160)/rx,2)+Math.pow((y-91)/50,2)<=1.1)GenesisService.lake.poke(id,Math.atan2(y-91,x-160),1);}}performClick();invalidate();return true;}
 @Override public boolean performClick(){super.performClick();return true;}
 public String report(){synchronized(GenesisService.LOCK){Lake.Organism o=organism();if(o==null)return "Organismo non presente";Lake l=GenesisService.lake;String result=String.format(Locale.US,"Salute %.1f%% | Energia %.2f / %.2f\nEtà %.3f g | Età fisiologica %.3f g\nVita residua condizionale %.2f g (non prognosi)\nStress %.3f | Danno %.3f | Adattamento %.1f%%\nDiametro %.2f µm | Flagello %.2f µm (scala descrittiva)\nMembrana %.2f nm | Integrità %.1f%% | Citoscheletro %.2f\nPressione esterna %.3f bar | Interna stimata %.3f bar\nGradiente osmotico %.3f bar | Segnale %.3f\nTatto %.2f | Vibrazione %.2f | Intensità chimica %.2f\nMassa %.3f u | Cibo totale %.2f u\nAcqua %.2f °C | O2 %.2f mg/L\nNeuroni %d | Generazione %d | Figli %d | Mutazioni %d\nAttivazioni %s\nImpulsi cumulativi %s\nUltima azione: spinta %.2f, sterzo %.2f; bilancio %.3f\nRegistrazioni recenti %d/64",100*o.health(),o.energy,o.maxEnergy,o.age,o.physiologicalAge,o.remaining(),o.currentStress,o.damage,o.adaptation*100,o.diameterUm,o.flagellumUm,o.membraneNm,o.membraneIntegrity*100,o.cytoskeleton,o.externalPressure,o.internalPressure,o.osmoBalance,o.pressureSignal,o.touch,o.sound,o.sensors[0],o.mass,o.totalFood,l.localTemperature(),l.effectiveOxygen(),o.n,o.generation,o.offspring,o.mutations,Arrays.toString(o.state),Arrays.toString(o.spikeCount),o.lastThrust,o.lastTurn,o.lastReward,o.history.size());Lake.Trace trace=o.history.peekLast();if(trace!=null)result+="\nUltimo campione giorno "+String.format(Locale.US,"%.4f",trace.day)+" | input "+Arrays.toString(trace.input);return result+String.format(Locale.US,"\nTermica: %.2f °C | optimum acclimatato %.2f °C | soglia %.2f °C\nFattore adattamento %.2f | metabolismo %.2fx | compatibilità %.1f%% | %s",o.bodyTemperature,o.temperatureOpt+o.acclimationOffset,o.adaptationThreshold,o.adaptationFactor,o.metabolicScale,100*o.thermalCompatibility,o.dormant?"DORMIENZA":"ATTIVO")+"\nPercezione: "+Lake.perception(o)+"\nAssociazioni (modello numerico): "+o.association.describe();}}
}
