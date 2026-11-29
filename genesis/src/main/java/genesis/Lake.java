package genesis;
import java.io.Serializable;
import java.util.*;
public final class Lake implements Serializable {
 private static final long serialVersionUID=2L;
 public static final int SIDE=48,SENSORS=10,LIMIT=80,MAX_NEURONS=32,FOUNDERS=2;
 public final Random random;
 public final double[] nutrient=new double[SIDE*SIDE];
 public final ArrayList<Organism> population=new ArrayList<>();
 public long tick,births,deaths,nextId=1,selectedId=1;
 public double days,daySeconds=600,gravity=9.81,density=998,depth=1,temperature=24,oxygen=8,salinity=.3,ph=7.4,flow=.08,turbulence=.03,light=1,regrowth=.5,surfaceBar=1.01325,daylight=12;
 public int waterColor=0xff10394b,floorColor=0xff756b55;
 public boolean paused=false; public String basis="C",solvent="H2O",elements="C,H,N,O,P,S"; public double mutation=.001;
 public static final class Organism implements Serializable {
  private static final long serialVersionUID=2L;
  public final long id,parent; public final int generation; public int n=2;
  public double x,y,z=1,heading,energy=26,mass=1,damage,toxin,age,phase,hue=.48,tail=1.8,radius=.55,digestion=.8,pressureTolerance=3,temperatureOpt=24,eyeGain=1,field=75,red=1,green=1,blue=1,oscillator,lensShape=0,eyeType=0,colors=16000,contrast=1,diameterUm=20,flagellumUm=30;
  public double[][] w,r; public double[] state,sensors=new double[SENSORS];
  Organism(long id,long parent,int gen,Random rng){this.id=id;this.parent=parent;generation=gen;x=4+rng.nextDouble()*40;y=4+rng.nextDouble()*40;heading=rng.nextDouble()*Math.PI*2;w=new double[n][SENSORS];r=new double[n][n];state=new double[n];for(int i=0;i<n;i++){for(int j=0;j<SENSORS;j++)w[i][j]=rng.nextGaussian()*.3;for(int j=0;j<n;j++)r[i][j]=rng.nextGaussian()*.1;}}
  void grow(Random rng){if(n>=MAX_NEURONS)return;int old=n++;double[][] nw=new double[n][SENSORS],nr=new double[n][n];for(int i=0;i<old;i++){nw[i]=w[i].clone();System.arraycopy(r[i],0,nr[i],0,old);}for(int j=0;j<SENSORS;j++)nw[old][j]=rng.nextGaussian()*.12;for(int i=0;i<n;i++){nr[i][old]=rng.nextGaussian()*.08;nr[old][i]=rng.nextGaussian()*.08;}w=nw;r=nr;state=Arrays.copyOf(state,n);}
 }
 public Lake(long seed){random=new Random(seed);for(int i=0;i<FOUNDERS;i++)population.add(new Organism(nextId++,0,0,random));for(int i=0;i<100;i++)nutrient[random.nextInt(nutrient.length)]=8;}
 static double clamp(double x,double a,double b){return Math.max(a,Math.min(b,x));}
 static double wrap(double x){return (x%SIDE+SIDE)%SIDE;}
 int index(double x,double y){return (int)wrap(y)*SIDE+(int)wrap(x);}
 public Organism selected(){for(Organism c:population)if(c.id==selectedId)return c;return null;}
 public double pressure(){return surfaceBar+density*gravity*depth/100000;}
 public double sun(){double hour=(days%1)*24;return hour<daylight?Math.max(.04,Math.sin(Math.PI*hour/Math.max(.1,daylight))):.035;}
 public void feed(double x,double y,double amount){int k=index(x,y);nutrient[k]=clamp(nutrient[k]+amount,0,20);}
 public void step(double dt,long manual,double forward,double turn){
  if(paused)return;tick++;double dd=dt/daySeconds;days+=dd;double solar=sun();
  for(int i=0;i<Math.max(1,(int)(24*regrowth));i++){int k=random.nextInt(nutrient.length);nutrient[k]=Math.min(20,nutrient[k]+.35);}
  ArrayList<Organism> children=new ArrayList<>();Iterator<Organism> it=population.iterator();
  while(it.hasNext()){Organism c=it.next();c.age+=dd;c.oscillator=(c.oscillator+dd+.04*dd*Math.sin(2*Math.PI*(days-c.oscillator)))%1;
   double rest=.65+.35*Math.cos(2*Math.PI*(c.oscillator-.5));
   int k=index(c.x,c.y);double h=c.heading, f=Math.toRadians(c.field/2),range=2;
   double l=nutrient[index(c.x+range*Math.cos(h-f),c.y+range*Math.sin(h-f))]/20;
   double rr=nutrient[index(c.x+range*Math.cos(h+f),c.y+range*Math.sin(h+f))]/20;
   double gain=c.eyeGain*light*solar*(.6*c.red+.3*c.green+.1*c.blue)*(c.eyeType==3?0:1);
   double pressureStress=Math.max(0,pressure()-c.pressureTolerance);
   double[] in={nutrient[k]/20,vision(l*gain,c),vision(rr*gain,c),vision(gain,c),clamp(c.energy/60,0,1),clamp(oxygen/8,0,1),clamp(pressureStress/5,0,1),clamp(turbulence,0,1),c.damage,rest};
   c.sensors=in;double[] old=c.state.clone();NativeCore.compute(c,in,old);
   double thrust=(.4+.6*(c.state[0]+1)/2)*rest, steering=c.state[1]*.7;
   if(c.id==manual){thrust=forward;steering=turn;}
   c.heading+=steering*dt;c.phase+=dt*(2+Math.abs(thrust)*8);
   c.x=wrap(c.x+dt*(Math.cos(c.heading)*thrust+flow+random.nextGaussian()*turbulence));
   c.y=wrap(c.y+dt*(Math.sin(c.heading)*thrust+random.nextGaussian()*turbulence));
   k=index(c.x,c.y);double eaten=Math.min(nutrient[k],dt*.8);nutrient[k]-=eaten;
   double tempStress=Math.max(0,Math.abs(temperature-c.temperatureOpt)-3)/10;
   double stress=pressureStress*.08+tempStress+Math.max(0,5-oxygen)*.10+Math.max(0,Math.abs(ph-7.4)-.5)*.1+Math.max(0,salinity-1)*.025+turbulence*.12;
   double reward=NativeCore.energy(eaten,c.digestion,oxygen,dt,c.n,thrust,stress);
   c.energy+=reward;c.damage=clamp(c.damage+dt*(stress*.008-.003*Math.max(0,reward)),0,1);
   if(reward>0&&c.energy>30){double growth=Math.min(reward*.04,2-c.mass);if(growth>0){c.mass+=growth;c.energy-=growth;}}
   NativeCore.plasticity(c,in,old,reward);
   if(tick%200==0&&c.energy>34&&c.n<MAX_NEURONS){c.grow(random);c.energy-=2;}
   if(c.energy<=0||c.damage>=1){it.remove();deaths++;continue;}
   if(c.energy>55&&c.mass>1.5&&c.age>.2&&population.size()+children.size()<LIMIT){
    Organism d=new Organism(nextId++,c.id,c.generation+1,random);d.n=c.n;d.w=new double[d.n][SENSORS];d.r=new double[d.n][d.n];d.state=new double[d.n];
    for(int i=0;i<d.n;i++){for(int j=0;j<SENSORS;j++)d.w[i][j]=clamp(c.w[i][j]+random.nextGaussian()*.05,-2,2);for(int j=0;j<d.n;j++)d.r[i][j]=clamp(c.r[i][j]+random.nextGaussian()*.03,-1,1);}
    d.hue=clamp(c.hue+random.nextGaussian()*.025,0,1);d.tail=clamp(c.tail+random.nextGaussian()*.08,.8,3);d.radius=clamp(c.radius+random.nextGaussian()*.02,.3,.9);d.digestion=clamp(c.digestion+random.nextGaussian()*.02,.3,1);d.pressureTolerance=clamp(c.pressureTolerance+random.nextGaussian()*.08,1,20);d.temperatureOpt=c.temperatureOpt;d.eyeGain=c.eyeGain;d.field=c.field;d.red=c.red;d.green=c.green;d.blue=c.blue;d.colors=c.colors;d.eyeType=c.eyeType;d.lensShape=c.lensShape;d.contrast=c.contrast;d.diameterUm=c.diameterUm;d.flagellumUm=c.flagellumUm;
    c.energy*=.5;d.energy=c.energy;c.mass*=.5;d.mass=c.mass;d.x=wrap(c.x+1);d.y=wrap(c.y+1);children.add(d);births++;
   }
  }population.addAll(children);
 }
 static double vision(double v,Organism c){double levels=Math.max(1,c.colors-1);return Math.rint(clamp((v-.5)*c.contrast+.5,0,1)*levels)/levels;}
 public String report(){return String.format(Locale.US,"G %.2f | Pop %d | Nati %d | Morti %d",days,population.size(),births,deaths);}
}
