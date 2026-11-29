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
 public boolean paused=false; public String basis="C",solvent="H2O",elements="C,H,N,O,P,S"; public double mutation=.01,mutationStrength=.08,evolutionFactor=1; public int parameterVersion=4; public double ammonia=0,nitrite=0,nitrate=5,co2=5,viscosity=1,attenuation=.1,tempSwing=1,foodEnergy=1,foodCapacity=20,nightLight=.035,flowDirection=0;
 public static final class Trace implements Serializable {private static final long serialVersionUID=1L; public final double day,reward,energy,pressure,thrust,turn; public final double[] input,activation;public final boolean[] spikes; Trace(double day,Organism c){this.day=day;reward=c.lastReward;energy=c.energy;pressure=c.pressureSignal;thrust=c.lastThrust;turn=c.lastTurn;input=c.sensors.clone();activation=c.state.clone();spikes=c.spikes.clone();}}
 public static final class Organism implements Serializable {
  private static final long serialVersionUID=2L;
  public final long id,parent; public final int generation; public int n=2;
  public double x,y,z=1,heading,energy=26,mass=1,damage,toxin,age,phase,hue=.48,tail=1.8,radius=.55,digestion=.8,pressureTolerance=3,temperatureOpt=24,eyeGain=1,field=75,red=1,green=1,blue=1,oscillator,lensShape=0,eyeType=0,colors=16000,contrast=1,diameterUm=20,flagellumUm=30;
  public double speed=1,turnRate=.7,tailFrequency=2,tailAmplitude=.55,metabolicFactor=1,plasticity=1,energyBalance,stressAverage,adaptation; public long mutations; public int traitVersion=4; public double intake=.8,repair=1,minOxygen=5,optPh=7.4,saltTolerance=1,maxAge=60,maturity=.2,reproEnergy=55,reproMass=1.5,maxEnergy=100,activityAtNight=.3,ammoniaTolerance=.1,nitriteTolerance=.1,co2Tolerance=20; public double currentStress,totalFood,physiologicalAge,agingRate=1,membraneNm=7,cytoskeleton=1,bodyAspect=1.35,nucleusFraction=.22,vacuoleFraction=.20,energyOrganelleFraction=.12,eyeFraction=.28,internalSalt=.3,osmoBalance,internalPressure=1,externalPressure=1,pressureSignal,membraneIntegrity=1,lastReward,lastThrust,lastTurn,lastIntake,spikeThreshold=.6;public long offspring;public long[] spikeCount=new long[2];public boolean[] spikes=new boolean[2];public double[] potential=new double[2],lastSpike=new double[]{-1,-1};public ArrayDeque<Trace> history=new ArrayDeque<>();public double health(){return Lake.clamp(1-damage,0,1)*Lake.clamp(energy/Math.max(1,maxEnergy*.25),0,1)*membraneIntegrity;}public double remaining(){return Math.max(0,maxAge-physiologicalAge)/Math.max(.1,agingRate);}void resizeMonitor(){int old=lastSpike.length;potential=Arrays.copyOf(potential,n);spikes=Arrays.copyOf(spikes,n);spikeCount=Arrays.copyOf(spikeCount,n);lastSpike=Arrays.copyOf(lastSpike,n);for(int i=old;i<n;i++)lastSpike[i]=-1;}
  public double[][] w,r; public double[] state,sensors=new double[SENSORS];
  Organism(long id,long parent,int gen,Random rng){this.id=id;this.parent=parent;generation=gen;x=4+rng.nextDouble()*40;y=4+rng.nextDouble()*40;heading=rng.nextDouble()*Math.PI*2;w=new double[n][SENSORS];r=new double[n][n];state=new double[n];for(int i=0;i<n;i++){for(int j=0;j<SENSORS;j++)w[i][j]=rng.nextGaussian()*.3;for(int j=0;j<n;j++)r[i][j]=rng.nextGaussian()*.1;}}
  void grow(Random rng){if(n>=MAX_NEURONS)return;int old=n++;double[][] nw=new double[n][SENSORS],nr=new double[n][n];for(int i=0;i<old;i++){nw[i]=w[i].clone();System.arraycopy(r[i],0,nr[i],0,old);}for(int j=0;j<SENSORS;j++)nw[old][j]=rng.nextGaussian()*.12;for(int i=0;i<n;i++){nr[i][old]=rng.nextGaussian()*.08;nr[old][i]=rng.nextGaussian()*.08;}w=nw;r=nr;state=Arrays.copyOf(state,n);resizeMonitor();}
 }
 private void readObject(java.io.ObjectInputStream in)throws java.io.IOException,ClassNotFoundException{in.defaultReadObject();if(parameterVersion<3){mutation=.01;mutationStrength=.08;evolutionFactor=1;parameterVersion=3;}if(parameterVersion<4){nitrate=5;co2=5;viscosity=1;attenuation=.1;tempSwing=1;foodEnergy=1;foodCapacity=20;nightLight=.035;parameterVersion=4;}for(Organism c:population)if(c.traitVersion<3){c.speed=1;c.turnRate=.7;c.tailFrequency=2;c.tailAmplitude=.55;c.metabolicFactor=1;c.plasticity=1;c.traitVersion=3;}for(Organism c:population)if(c.traitVersion<4){c.intake=.8;c.repair=1;c.minOxygen=5;c.optPh=7.4;c.saltTolerance=1;c.maxAge=60;c.maturity=.2;c.reproEnergy=55;c.reproMass=1.5;c.maxEnergy=100;c.activityAtNight=.3;c.ammoniaTolerance=.1;c.nitriteTolerance=.1;c.co2Tolerance=20;c.physiologicalAge=c.age;c.agingRate=1;c.membraneNm=7;c.cytoskeleton=1;c.bodyAspect=1.35;c.nucleusFraction=.22;c.vacuoleFraction=.20;c.energyOrganelleFraction=.12;c.eyeFraction=.28;c.internalSalt=.3;c.membraneIntegrity=1;c.internalPressure=pressure();c.externalPressure=pressure();c.history=new ArrayDeque<>();c.spikeThreshold=.6;c.potential=new double[c.n];c.spikes=new boolean[c.n];c.spikeCount=new long[c.n];c.lastSpike=new double[c.n];Arrays.fill(c.lastSpike,-1);c.traitVersion=4;}}
 private double mutate(double x,double low,double high,Organism child){if(random.nextDouble()<clamp(mutation*evolutionFactor,0,1)){child.mutations++;return clamp(x+random.nextGaussian()*mutationStrength*(high-low),low,high);}return x;}
 public void stepReal(double seconds,long manual,double forward,double turn){if(paused||seconds<=0)return;double elapsed=seconds*3600/daySeconds;int n=Math.max(1,(int)Math.ceil(elapsed/.25));for(int i=0;i<n;i++)step(elapsed/n,manual,forward,turn);}
 public double advanceBudget(double seconds,long manual,double forward,double turn,int maxSteps,long budgetNanos){if(paused||seconds<=0)return 0;double target=seconds*3600/Math.max(1,daySeconds),done=0;long start=System.nanoTime();for(int i=0;i<maxSteps&&done+1e-9<target;i++){if(i>0&&System.nanoTime()-start>=budgetNanos)break;double dt=Math.min(.25,target-done);step(dt,manual,forward,turn);done+=dt;}return done/3600;}
 public double localTemperature(){return temperature+tempSwing*Math.sin(2*Math.PI*(days-.25));}
 public double localLight(){return sun()*light*Math.exp(-attenuation*depth);}
 public Lake(long seed){random=new Random(seed);for(int i=0;i<FOUNDERS;i++)population.add(new Organism(nextId++,0,0,random));for(int i=0;i<100;i++)nutrient[random.nextInt(nutrient.length)]=8;}
 static double clamp(double x,double a,double b){return Math.max(a,Math.min(b,x));}
 static double wrap(double x){return (x%SIDE+SIDE)%SIDE;}
 int index(double x,double y){return (int)wrap(y)*SIDE+(int)wrap(x);}
 public Organism selected(){for(Organism c:population)if(c.id==selectedId)return c;return null;}
 public double pressure(){return surfaceBar+density*gravity*depth/100000;}
 public double sun(){double hour=(days%1)*24;return hour<daylight?Math.max(nightLight,Math.sin(Math.PI*hour/Math.max(.1,daylight))):nightLight;}
 public void feed(double x,double y,double amount){int k=index(x,y);nutrient[k]=clamp(nutrient[k]+amount,0,foodCapacity);}
 public void step(double dt,long manual,double forward,double turn){
  if(paused)return;tick++;double dd=dt/3600;days+=dd;double solar=sun();
  for(int i=0,n=(int)(240*regrowth*dt+random.nextDouble());i<n;i++){int k=random.nextInt(nutrient.length);nutrient[k]=Math.min(foodCapacity,nutrient[k]+.35*clamp(nitrate/5,0,2));}
  ArrayList<Organism> children=new ArrayList<>();Iterator<Organism> it=population.iterator();
  while(it.hasNext()){Organism c=it.next();c.age+=dd;c.oscillator=(c.oscillator+dd+.04*dd*Math.sin(2*Math.PI*(days-c.oscillator)))%1;
   double rest=c.activityAtNight+(1-c.activityAtNight)*(.5+.5*Math.cos(2*Math.PI*(c.oscillator-.5)));
   int k=index(c.x,c.y);double h=c.heading, f=Math.toRadians(c.field/2),range=2;
   double l=nutrient[index(c.x+range*Math.cos(h-f),c.y+range*Math.sin(h-f))]/Math.max(1,foodCapacity);
   double rr=nutrient[index(c.x+range*Math.cos(h+f),c.y+range*Math.sin(h+f))]/Math.max(1,foodCapacity);
   double gain=c.eyeGain*localLight()*(.6*c.red+.3*c.green+.1*c.blue)*(c.eyeType==3?0:1);
   c.externalPressure=pressure();double osmotic=2*0.0831446*(273.15+localTemperature())*(c.internalSalt-salinity)/58.44;c.osmoBalance=osmotic;c.internalPressure=Math.max(0,c.externalPressure+osmotic);c.pressureSignal=clamp(Math.abs(osmotic)/Math.max(.1,c.cytoskeleton)+Math.max(0,c.externalPressure-c.pressureTolerance)/5,0,1);double pressureStress=Math.max(0,c.externalPressure-c.pressureTolerance)+Math.abs(osmotic)*.1/Math.max(.1,c.cytoskeleton);
   double[] in={clamp(nutrient[k]/Math.max(1,foodCapacity),0,1),vision(l*gain,c),vision(rr*gain,c),vision(gain,c),clamp(c.energy/60,0,1),clamp(oxygen/Math.max(1,c.minOxygen),0,1),c.pressureSignal,clamp(turbulence,0,1),c.damage,rest};
   c.sensors=in;double[] old=c.state.clone();NativeCore.compute(c,in,old);for(int i=0;i<c.n;i++){c.potential[i]=Math.max(0,c.potential[i]*Math.exp(-dt/.4)+Math.max(0,c.state[i])*dt*3);c.spikes[i]=c.potential[i]>=c.spikeThreshold;if(c.spikes[i]){c.spikeCount[i]++;c.lastSpike[i]=days;c.potential[i]=0;}}
   double thrust=(.4+.6*(c.state[0]+1)/2)*rest*c.speed/Math.max(.2,viscosity), steering=c.state[1]*c.turnRate;
   if(c.id==manual){thrust=forward*c.speed;steering=turn*c.turnRate/.7;}
   c.heading+=steering*dt;c.phase+=dt*(c.tailFrequency+Math.abs(thrust)*8);
   c.x=wrap(c.x+dt*(Math.cos(c.heading)*thrust+flow*Math.cos(Math.toRadians(flowDirection))+random.nextGaussian()*turbulence));
   c.y=wrap(c.y+dt*(Math.sin(c.heading)*thrust+flow*Math.sin(Math.toRadians(flowDirection))+random.nextGaussian()*turbulence));
   k=index(c.x,c.y);double eaten=Math.min(nutrient[k],dt*c.intake);nutrient[k]-=eaten;c.totalFood+=eaten;c.lastIntake=eaten;
   double tempStress=Math.max(0,Math.abs(localTemperature()-c.temperatureOpt)-3)/10;
   double stress=pressureStress*.08+tempStress+Math.max(0,c.minOxygen-oxygen)*.10+Math.max(0,Math.abs(ph-c.optPh)-.5)*.1+Math.max(0,salinity-c.saltTolerance)*.025+turbulence*.12+Math.max(0,ammonia-c.ammoniaTolerance)*.2+Math.max(0,nitrite-c.nitriteTolerance)*.2+Math.max(0,co2-c.co2Tolerance)*.01;c.currentStress=stress;
   double reward=NativeCore.energy(eaten*foodEnergy,c.digestion,oxygen*5/Math.max(.1,c.minOxygen),dt*c.metabolicFactor,c.n,thrust,stress);double alpha=1-Math.exp(-dt/60);c.energyBalance+=(reward/dt-c.energyBalance)*alpha;c.stressAverage+=(stress-c.stressAverage)*alpha;c.adaptation=clamp(.5+.5*Math.tanh(c.energyBalance*3-c.stressAverage)-.5*c.damage,0,1);
   c.lastReward=reward;c.lastThrust=thrust;c.lastTurn=steering;c.energy=Math.min(c.maxEnergy,c.energy+reward);c.damage=clamp(c.damage+dt*(stress*.008-.003*c.repair*Math.max(0,reward)),0,1);
   if(reward>0&&c.energy>30){double growth=Math.min(reward*.04,2-c.mass);if(growth>0){c.mass+=growth;c.energy-=growth;}}
   NativeCore.plasticity(c,in,old,reward*c.plasticity*evolutionFactor);
   if(c.energy>34&&c.n<MAX_NEURONS&&random.nextDouble()<Math.min(1,dt*evolutionFactor/20)){c.grow(random);c.energy-=2;}
   c.membraneIntegrity=clamp(c.membraneIntegrity-dt*.0002*c.pressureSignal/Math.max(.2,c.membraneNm/7)+dt*.0001*c.repair*Math.max(0,reward),0,1);c.agingRate=1+Math.min(8,stress)+2*c.damage+2*Math.max(0,1-c.health());c.physiologicalAge+=dd*c.agingRate;if(tick%8==0){c.history.addLast(new Trace(days,c));if(c.history.size()>64)c.history.removeFirst();}
   if(c.energy<=0||c.damage>=1||c.membraneIntegrity<=0||c.physiologicalAge>=c.maxAge){it.remove();deaths++;continue;}
   if(c.energy>c.reproEnergy&&c.mass>c.reproMass&&c.age>c.maturity&&population.size()+children.size()<LIMIT){
    Organism d=new Organism(nextId++,c.id,c.generation+1,random);d.n=c.n;d.w=new double[d.n][SENSORS];d.r=new double[d.n][d.n];d.state=new double[d.n];
    for(int i=0;i<d.n;i++){for(int j=0;j<SENSORS;j++)d.w[i][j]=mutate(c.w[i][j],-2,2,d);for(int j=0;j<d.n;j++)d.r[i][j]=mutate(c.r[i][j],-1,1,d);}
    d.hue=mutate(c.hue,0,1,d);d.tail=mutate(c.tail,.8,4,d);d.radius=mutate(c.radius,.3,1.5,d);d.digestion=mutate(c.digestion,.1,1,d);d.pressureTolerance=mutate(c.pressureTolerance,1,30,d);d.speed=mutate(c.speed,.05,3,d);d.turnRate=mutate(c.turnRate,.05,3,d);d.tailFrequency=mutate(c.tailFrequency,.1,12,d);d.tailAmplitude=mutate(c.tailAmplitude,0,1.2,d);d.metabolicFactor=mutate(c.metabolicFactor,.1,3,d);d.plasticity=mutate(c.plasticity,0,3,d);d.temperatureOpt=c.temperatureOpt;d.eyeGain=c.eyeGain;d.field=c.field;d.red=c.red;d.green=c.green;d.blue=c.blue;d.colors=c.colors;d.eyeType=c.eyeType;d.lensShape=c.lensShape;d.contrast=c.contrast;d.diameterUm=c.diameterUm;d.flagellumUm=c.flagellumUm;d.resizeMonitor();d.intake=mutate(c.intake,0.05,3,d);d.repair=mutate(c.repair,0,3,d);d.minOxygen=mutate(c.minOxygen,0.1,15,d);d.optPh=mutate(c.optPh,4,10,d);d.saltTolerance=mutate(c.saltTolerance,0,50,d);d.maxAge=mutate(c.maxAge,1,365,d);d.maturity=mutate(c.maturity,0.01,30,d);d.reproEnergy=mutate(c.reproEnergy,10,200,d);d.reproMass=mutate(c.reproMass,0.7,1.95,d);d.maxEnergy=mutate(c.maxEnergy,30,300,d);d.activityAtNight=mutate(c.activityAtNight,0,1,d);d.ammoniaTolerance=mutate(c.ammoniaTolerance,0,5,d);d.nitriteTolerance=mutate(c.nitriteTolerance,0,5,d);d.co2Tolerance=mutate(c.co2Tolerance,0,100,d);d.membraneNm=mutate(c.membraneNm,3,30,d);d.cytoskeleton=mutate(c.cytoskeleton,0.1,3,d);d.bodyAspect=mutate(c.bodyAspect,0.5,3,d);d.nucleusFraction=mutate(c.nucleusFraction,0.05,0.35,d);d.vacuoleFraction=mutate(c.vacuoleFraction,0.05,0.35,d);d.energyOrganelleFraction=mutate(c.energyOrganelleFraction,0.05,0.25,d);d.eyeFraction=mutate(c.eyeFraction,0.05,0.45,d);d.internalSalt=mutate(c.internalSalt,0,50,d);d.spikeThreshold=mutate(c.spikeThreshold,0.1,2,d);c.offspring++;
    c.energy*=.5;d.energy=c.energy;c.mass*=.5;d.mass=c.mass;d.x=wrap(c.x+1);d.y=wrap(c.y+1);children.add(d);births++;
   }
  }population.addAll(children);
 }
 static double vision(double v,Organism c){if(c.eyeType==3)return 0;double levels=Math.max(1,c.colors-1);return Math.rint(clamp((v-.5)*c.contrast+.5,0,1)*levels)/levels;}
 public String report(){int mins=(int)((days%1)*1440);return String.format(Locale.US,"G %d %02d:%02d | Pop %d | Nati %d | Morti %d",(long)days,mins/60,mins%60,population.size(),births,deaths);}
}
