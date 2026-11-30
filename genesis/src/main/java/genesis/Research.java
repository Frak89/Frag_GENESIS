package genesis;
import java.io.*;
import java.util.*;

// Instrumentation is observer-only except the social expectation input.
// All recordings are bounded. No labels are tokens in the neural network.
final class Research {
 static final String[] LABELS={"Nutrienti","Luce","Fame","Tatto","Suono esterno","Suono di un altro","Cibo sopra","Cibo sotto","Terra","Energia positiva","Ingestione","Danno","Esplorazione"};
 static final class Event implements Serializable{
  private static final long serialVersionUID=1L;
  final double day,x,y,energy,reward;final int neurons;final long peer;final String kind;
  Event(Lake l,Lake.Organism c,String k,double reward){day=l.days;x=c.x;y=c.y;energy=c.energy;this.reward=reward;neurons=c.n;peer=c.heardFrom;kind=k;}
 }
 static final class Observation implements Serializable{
  private static final long serialVersionUID=1L;
  final long[] hits=new long[LABELS.length],pairs=new long[LABELS.length*LABELS.length];long samples,satedSamples,satedNovel;
  final ArrayDeque<Event> events=new ArrayDeque<>();double lastDay=-1;int previousMask,previousNeurons=-1;boolean previousLand;
  void sample(Lake l,Lake.Organism c,double reward,double dt){
   int mask=(c.sensors[0]>.25?1:0)|(c.sensors[3]>.15?2:0)|(c.hunger>.6?4:0)|(c.touch>.15?8:0)|(c.heardIntensity>.05&&c.heardFrom==0?16:0)|(c.heardIntensity>.05&&c.heardFrom>0?32:0)|(c.foodAbove>.1?64:0)|(c.foodBelow>.1?128:0)|(c.onLand?256:0)|(reward>0?512:0)|(c.lastIntake>0?1024:0)|(c.impactDamage+c.entityDamage>.0001?2048:0)|(c.challengeNovelty>.5?4096:0);
   // Observe on a regular reference-time grid rather than every simulation tick.
   if(lastDay>=0&&(l.days-lastDay)*l.physicalDayScale()<.99)return;
   lastDay=l.days;samples++;if(c.hunger<.25){satedSamples++;if(c.challengeNovelty>.5)satedNovel++;}for(int i=0;i<LABELS.length;i++)if((mask&(1<<i))!=0){hits[i]++;for(int j=i+1;j<LABELS.length;j++)if((mask&(1<<j))!=0)pairs[i*LABELS.length+j]++;}
   int rising=mask&~previousMask;for(int i:new int[]{5,8,10,11,12})if((rising&(1<<i))!=0)add(new Event(l,c,LABELS[i],reward/dt));
   if(previousNeurons>=0&&c.n!=previousNeurons)add(new Event(l,c,"Neuroni "+previousNeurons+" → "+c.n,reward/dt));
   if(previousLand&&!c.onLand)add(new Event(l,c,"Ritorno in acqua",reward/dt));
   previousNeurons=c.n;previousMask=mask;previousLand=c.onLand;
  }
  void add(Event e){events.addLast(e);while(events.size()>48)events.removeFirst();}
  double lift(int i,int j){if(i>j){int k=i;i=j;j=k;}return hits[i]==0||hits[j]==0?0:pairs[i*LABELS.length+j]*(double)samples/(hits[i]*(double)hits[j]);}
  String report(){StringBuilder s=new StringBuilder("MAPPA ASSOCIATIVA · co-occorrenze osservate, non concetti linguistici\nCampioni "+samples+" | novità a sazietà: "+satedNovel+"/"+satedSamples+" campioni (non prova di curiosità intrinseca)");ArrayList<int[]> links=new ArrayList<>();for(int i=0;i<LABELS.length;i++)for(int j=i+1;j<LABELS.length;j++)if(pairs[i*LABELS.length+j]>=5&&lift(i,j)>1.05)links.add(new int[]{i,j});links.sort((a,b)->Double.compare(lift(b[0],b[1]),lift(a[0],a[1])));for(int[] p:links.subList(0,Math.min(12,links.size())))s.append(String.format(Locale.ITALY,"\n%s ↔ %s | %d campioni | lift %.2f",LABELS[p[0]],LABELS[p[1]],pairs[p[0]*LABELS.length+p[1]],lift(p[0],p[1])));s.append("\n\nMEMORIA EPISODICA · osservatore");for(Event e:events)s.append(String.format(Locale.ITALY,"\ng %.5f · %s · E %.2f · posizione %.1f, %.1f",e.day,e.kind,e.energy,e.x,e.y));return s.toString();}
 }
 static final class Peer implements Serializable{
  private static final long serialVersionUID=1L;
  long samples;double exposure,rate,approach;long encounters;
 }
 static final class Social implements Serializable{
  private static final long serialVersionUID=1L;
  final LinkedHashMap<Long,Peer> peers=new LinkedHashMap<>();long samples,encounters;long lastPeer;double lastDistance=Double.NaN,expected=.5;
  void observe(Lake.Organism c,double dt,double reward){if(c.heardFrom<=0||c.heardIntensity<.05){lastPeer=0;lastDistance=Double.NaN;expected=.5;return;}long id=c.heardFrom;Peer p=peers.get(id);if(p==null){if(peers.size()>=8)peers.remove(peers.keySet().iterator().next());p=new Peer();peers.put(id,p);}if(lastPeer!=id){encounters++;p.encounters++;}p.samples++;samples++;p.exposure+=dt;double alpha=1-Math.exp(-dt/10);p.rate+=alpha*(reward/dt-p.rate);p.approach+=alpha*(Math.cos(c.heardAngle)*c.lastThrust-p.approach);lastPeer=id;expected=p.exposure>=10?Lake.clamp(.5+p.rate,0,1):.5;}
  String report(){StringBuilder s=new StringBuilder("INTERAZIONI ACUSTICHE · associazioni per emittente osservate, non linguaggio\nIncontri "+encounters+" | campioni "+samples);for(Map.Entry<Long,Peer> e:peers.entrySet()){Peer p=e.getValue();s.append(String.format(Locale.ITALY,"\n#%d | %.1f s | %d incontri | esito energetico atteso %+.4f | spinta verso suono %+.3f%s",e.getKey(),p.exposure,p.encounters,p.rate,p.approach,p.exposure>=10?"":" (preliminare)"));}return s.toString();}
 }
 static final class Benchmark implements Serializable{
  private static final long serialVersionUID=1L;
  final long id;final double day;final String scenario;final double trained,control,trainedFood,controlFood;final int trainedSurvival,controlSurvival,steps;
  Benchmark(long id,double day,String scenario,double[] a,double[] b,int steps){this.id=id;this.day=day;this.scenario=scenario;trained=a[0];control=b[0];trainedFood=a[1];controlFood=b[1];trainedSurvival=(int)a[2];controlSurvival=(int)b[2];this.steps=steps;}
  String report(){return String.format(Locale.ITALY,"#%d · %s · g %.3f\nBilancio energia: memoria %+.3f vs controllo %+.3f (Δ %+.3f)\nCibo: %.3f vs %.3f\nVivi a fine prova: %d / %d · %d step per replica\nStessa rete/genoma; controllo senza tabella strategie. Due repliche per condizione; non prova di coscienza.",id,scenario,day,trained,control,trained-control,trainedFood,controlFood,trainedSurvival,controlSurvival,steps);}
 }
 static byte[] encode(Object o)throws IOException{ByteArrayOutputStream b=new ByteArrayOutputStream();try(ObjectOutputStream out=new ObjectOutputStream(b)){out.writeObject(o);}return b.toByteArray();}
 static Lake.Organism cloneOrganism(byte[] b)throws IOException,ClassNotFoundException{try(ObjectInputStream in=new ObjectInputStream(new ByteArrayInputStream(b))){return (Lake.Organism)in.readObject();}}
 static Benchmark test(byte[] snapshot,long id,double day,int scenario)throws Exception{
  String[] names={"Cibo localizzato","Labirinto","Cibo e segnale acustico"};int n=480;double[] trained=new double[3],control=new double[3];
  for(int replica=0;replica<2;replica++)for(int condition=0;condition<2;condition++){
   Lake w=new Lake(74123L+replica);w.population.clear();w.suspended.clear();w.soloMode=true;w.deepLimit=0;w.populationLimit=1;w.benchmarkFrozen=true;w.regrowth=0;w.temperature=24;w.tempSwing=0;w.turbulence=0;w.flow=0;w.days=.5;Arrays.fill(w.nutrient,0);Arrays.fill(w.fungi,null);Arrays.fill(w.algae,0);
   Lake.Organism c=cloneOrganism(snapshot);c.x=44;c.y=48;c.altitude=0;c.heading=0;c.energy=Math.min(c.maxEnergy*.7,70);c.damage=0;c.membraneIntegrity=1;c.physiologicalAge=0;c.dormant=false;c.coldSleep=false;c.onLand=false;c.skills.context=-1;c.skills.elapsed=c.skills.rewardSum=c.skills.foodSum=c.skills.impactSum=0;c.skills.previousAction=c.skills.olderAction=-1;c.skills.frozen=true;
   if(condition==1){c.skills=new Lake.Skills();c.skills.frozen=true;}w.population.add(c);w.selectedId=c.id;
   for(int y=46;y<=50;y++)for(int x=49;x<=53;x++)w.feed(x,y,12);
   if(scenario==1)w.addMaze(46,45,0);
   if(scenario==2){w.challengeEnabled=true;w.challengeInterval=10;w.challengeX=51;w.challengeY=48;w.challengeFood=4;}
   double e=c.energy,f=c.totalFood;for(int i=0;i<n&&!w.population.isEmpty();i++)w.step(.25,-1,0,0);
   double[] r=condition==0?trained:control;r[0]+=(c.energy-e)/2;r[1]+=(c.totalFood-f)/2;r[2]+=w.population.isEmpty()?0:1;
  }
  return new Benchmark(id,day,names[Math.max(0,Math.min(2,scenario))],trained,control,n);
 }
 static final class Stage implements Serializable{
  private static final long serialVersionUID=1L;final long id,parent,species;final int generation,neurons,limbs;final double day,hue,diameter,aspect,tail;final String kind;final boolean hasModel,land;final double radius,eye,lens,tailAmp,frequency,limbLength,limbFlex,mouth,mouthOpen,phase;
  Stage(Lake l,Lake.Organism c,String kind){id=c.id;parent=c.parent;species=c.speciesId;generation=c.generation;neurons=c.n;limbs=c.limbs();day=l.days;hue=c.hue;diameter=c.diameterUm;aspect=c.bodyAspect;tail=c.tail;this.kind=kind;hasModel=true;land=c.onLand;radius=c.radius*Math.cbrt(c.mass);eye=c.eyeFraction;lens=c.lensShape;tailAmp=c.tailAmplitude;frequency=Math.max(.1,c.tailFrequency+Math.abs(c.lastThrust)*8);limbLength=c.limbLength;limbFlex=c.limbFlex;mouth=c.mouthSize;mouthOpen=c.mouthOpen;phase=c.phase;}
  String describe(){return String.format(Locale.ITALY,"g %.4f · #%d / G%d / S%d · %s · %d N · %d appendici · %.2f µm",day,id,generation,species,kind,neurons,limbs,diameter);}
 }
}
