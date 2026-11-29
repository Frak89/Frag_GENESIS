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
 public double days,daySeconds=3600,gravity=9.81,density=998,depth=1,temperature=24,oxygen=8,salinity=.3,ph=7.4,flow=.08,turbulence=.03,light=1,regrowth=.5,surfaceBar=1.01325,daylight=12;
 public int waterColor=0xff10394b,floorColor=0xff756b55;
 public boolean paused=false; public String basis="C",solvent="H2O",elements="C,H,N,O,P,S"; public double mutation=.01,mutationStrength=.08,evolutionFactor=1; public int parameterVersion=3;
 public static final class Organism implements Serializable {
  private static final long serialVersionUID=2L;
  public final long id,parent; public final int generation; public int n=2;
  public double x,y,z=1,heading,energy=26,mass=1,damage,toxin,age,phase,hue=.48,tail=1.8,radius=.55,digestion=.8,pressureTolerance=3,temperatureOpt=24,eyeGain=1,field=75,red=1,green=1,blue=1,oscillator,lensShape=0,eyeType=0,colors=16000,contrast=1,diameterUm=20,flagellumUm=30;
  public double speed=1,turnRate=.7,tailFrequency=2,tailAmplitude=.55,metabolicFactor=1,plasticity=1,energyBalance,stressAverage,adaptation; public long mutations; public int traitVersion=3;
  public double[][] w,r; public double[] state,sensors=new double[SENSORS];
  Organism(long id,long parent,int gen,Random rng){this.id=id;this.parent=parent;generation=gen;x=4+rng.nextDouble()*40;y=4+rng.nextDouble()*40;heading=rng.nextDouble()*Math.PI*2;w=new double[n][SENSORS];r=new double[n][n];state=new double[n];for(int i=0;i<n;i++){for(int j=0;j<SENSORS;j++)w[i][j]=rng.nextGaussian()*.3;for(int j=0;j<n;j++)r[i][j]=rng.nextGaussian()*.1;}}
  void grow(Random rng){if(n>=MAX_NEURONS)return;int old=n++;double[][] nw=new double[n][SENSORS],nr=new double[n][n];for(int i=0;i<old;i++){nw[i]=w[i].clone();System.arraycopy(r[i],0,nr[i],0,old);}for(int j=0;j<SENSORS;j++)nw[old][j]=rng.nextGaussian()*.12;for(int i=0;i<n;i++){nr[i][old]=rng.nextGaussian()*.08;nr[old][i]=rng.nextGaussian()*.08;}w=nw;r=nr;state=Arrays.copyOf(state,n);}
 }
 private void readObject(java.io.ObjectInputStream in)throws java.io.IOException,ClassNotFoundException{in.defaultReadObject();if(parameterVersion<3){mutation=.01;mutationStrength=.08;evolutionFactor=1;parameterVersion=3;}for(Organism c:population)if(c.traitVersion<3){c.speed=1;c.turnRate=.7;c.tailFrequency=2;c.tailAmplitude=.55;c.metabolicFactor=1;c.plasticity=1;c.traitVersion=3;}}
 private double mutate(double x,double low,double high,Organism child){if(random.nextDouble()<clamp(mutation*evolutionFactor,0,1)){child.mutations++;return clamp(x+random.nextGaussian()*mutationStrength*(high-low),low,high);}return x;}
 public void stepReal(double seconds,long manual,double forward,double turn){if(paused||seconds<=0)return;double elapsed=seconds*3600/daySeconds;int n=Math.max(1,(int)Math.ceil(elapsed/.25));for(int i=0;i<n;i++)step(elapsed/n,manual,forward,turn);}
 public Lake(long seed){random=new Random(seed);for(int i=0;i<FOUNDERS;i++)population.add(new Organism(nextId++,0,0,random));for(int i=0;i<100;i++)nutrient[random.nextInt(nutrient.length)]=8;}
 static double clamp(double x,double a,double b){return Math.max(a,Math.min(b,x));}
 static double wrap(double x){return (x%SIDE+SIDE)%SIDE;}
 int index(double x,double y){return (int)wrap(y)*SIDE+(int)wrap(x);}
 public Organism selected(){for(Organism c:population)if(c.id==selectedId)return c;return null;}
 public double pressure(){return surfaceBar+density*gravity*depth/100000;}
 public double sun(){double hour=(days%1)*24;return hour<daylight?Math.max(.04,Math.sin(Math.PI*hour/Math.max(.1,daylight))):.035;}
 public void feed(double x,double y,double amount){int k=index(x,y);nutrient[k]=clamp(nutrient[k]+amount,0,20);}
 public void step(double dt,long manual,double forward,double turn){
  if(paused)return;tick++;double dd=dt/3600;days+=dd;double solar=sun();
  for(int i=0,n=(int)(240*regrowth*dt+random.nextDouble());i<n;i++){int k=random.nextInt(nutrient.length);nutrient[k]=Math.min(20,nutrient[k]+.35);}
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
   double thrust=(.4+.6*(c.state[0]+1)/2)*rest*c.speed, steering=c.state[1]*c.turnRate;
   if(c.id==manual){thrust=forward*c.speed;steering=turn*c.turnRate/.7;}
   c.heading+=steering*dt;c.phase+=dt*(c.tailFrequency+Math.abs(thrust)*8);
   c.x=wrap(c.x+dt*(Math.cos(c.heading)*thrust+flow+random.nextGaussian()*turbulence));
   c.y=wrap(c.y+dt*(Math.sin(c.heading)*thrust+random.nextGaussian()*turbulence));
   k=index(c.x,c.y);double eaten=Math.min(nutrient[k],dt*.8);nutrient[k]-=eaten;
   double tempStress=Math.max(0,Math.abs(temperature-c.temperatureOpt)-3)/10;
   double stress=pressureStress*.08+tempStress+Math.max(0,5-oxygen)*.10+Math.max(0,Math.abs(ph-7.4)-.5)*.1+Math.max(0,salinity-1)*.025+turbulence*.12;
   double reward=NativeCore.energy(eaten,c.digestion,oxygen,dt*c.metabolicFactor,c.n,thrust,stress);double alpha=1-Math.exp(-dt/60);c.energyBalance+=(reward/dt-c.energyBalance)*alpha;c.stressAverage+=(stress-c.stressAverage)*alpha;c.adaptation=clamp(.5+.5*Math.tanh(c.energyBalance*3-c.stressAverage)-.5*c.damage,0,1);
   c.energy+=reward;c.damage=clamp(c.damage+dt*(stress*.008-.003*Math.max(0,reward)),0,1);
   if(reward>0&&c.energy>30){double growth=Math.min(reward*.04,2-c.mass);if(growth>0){c.mass+=growth;c.energy-=growth;}}
   NativeCore.plasticity(c,in,old,reward*c.plasticity*evolutionFactor);
   if(c.energy>34&&c.n<MAX_NEURONS&&random.nextDouble()<Math.min(1,dt*evolutionFactor/20)){c.grow(random);c.energy-=2;}
   if(c.energy<=0||c.damage>=1){it.remove();deaths++;continue;}
   if(c.energy>55&&c.mass>1.5&&c.age>.2&&population.size()+children.size()<LIMIT){
    Organism d=new Organism(nextId++,c.id,c.generation+1,random);d.n=c.n;d.w=new double[d.n][SENSORS];d.r=new double[d.n][d.n];d.state=new double[d.n];
    for(int i=0;i<d.n;i++){for(int j=0;j<SENSORS;j++)d.w[i][j]=mutate(c.w[i][j],-2,2,d);for(int j=0;j<d.n;j++)d.r[i][j]=mutate(c.r[i][j],-1,1,d);}
    d.hue=mutate(c.hue,0,1,d);d.tail=mutate(c.tail,.8,4,d);d.radius=mutate(c.radius,.3,1.5,d);d.digestion=mutate(c.digestion,.1,1,d);d.pressureTolerance=mutate(c.pressureTolerance,1,30,d);d.speed=mutate(c.speed,.05,3,d);d.turnRate=mutate(c.turnRate,.05,3,d);d.tailFrequency=mutate(c.tailFrequency,.1,12,d);d.tailAmplitude=mutate(c.tailAmplitude,0,1.2,d);d.metabolicFactor=mutate(c.metabolicFactor,.1,3,d);d.plasticity=mutate(c.plasticity,0,3,d);d.temperatureOpt=c.temperatureOpt;d.eyeGain=c.eyeGain;d.field=c.field;d.red=c.red;d.green=c.green;d.blue=c.blue;d.colors=c.colors;d.eyeType=c.eyeType;d.lensShape=c.lensShape;d.contrast=c.contrast;d.diameterUm=c.diameterUm;d.flagellumUm=c.flagellumUm;
    c.energy*=.5;d.energy=c.energy;c.mass*=.5;d.mass=c.mass;d.x=wrap(c.x+1);d.y=wrap(c.y+1);children.add(d);births++;
   }
  }population.addAll(children);
 }
 static double vision(double v,Organism c){double levels=Math.max(1,c.colors-1);return Math.rint(clamp((v-.5)*c.contrast+.5,0,1)*levels)/levels;}
 public String report(){int mins=(int)((days%1)*1440);return String.format(Locale.US,"G %d %02d:%02d | Pop %d | Nati %d | Morti %d",(long)days,mins/60,mins%60,population.size(),births,deaths);}
}
