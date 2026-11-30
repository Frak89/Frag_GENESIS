package genesis;
import java.util.*;
/** Render-only snapshots, published by the simulation thread. No neural or genetic state copied. */
final class RenderFrame {
 final long at=System.nanoTime();final long environmentAt; final int waterColor,floorColor; final boolean landEnabled; final float light; final double flow,turbulence,direction,oxygen; final double[] plants,algae;final ArrayList<Fungus> fungi=new ArrayList<>();final ArrayList<Entity> entities=new ArrayList<>();final ArrayList<Organism> population=new ArrayList<>(); final Organism selected;
 RenderFrame(Lake l){this(l,null);}RenderFrame(Lake l,RenderFrame previous){waterColor=l.waterColor;floorColor=l.floorColor;landEnabled=l.landEnabled;light=(float)l.localLight();flow=l.effectiveFlow();turbulence=l.turbulence;direction=Math.toRadians(l.flowDirection);oxygen=l.effectiveOxygen();if(previous!=null&&at-previous.environmentAt<250000000L){plants=previous.plants;algae=previous.algae;environmentAt=previous.environmentAt;}else{plants=l.plants.clone();algae=l.algae.clone();environmentAt=at;}Lake.Organism chosen=l.selected();Organism found=null;for(Lake.Organism c:l.population){Organism o=new Organism(l,c);population.add(o);if(c==chosen)found=o;}selected=found;for(Lake.Fungus f:l.fungi)if(f!=null)fungi.add(new Fungus(f));for(Lake.WorldEntity e:l.entities)entities.add(new Entity(e));}
 Organism selected(){return selected;} double localLight(){return light;} boolean landAt(double x,double y){return landEnabled&&Lake.terrainHeight(x,y)>=7;} double renderHeight(Organism o){return o.height;}
 static final class Entity{final long id;final double x,y,altitude,radius,hue,brightness,hardness;final boolean moving;Entity(Lake.WorldEntity e){id=e.id;x=e.x;y=e.y;altitude=e.altitude;radius=e.radius;hue=e.hue;brightness=e.brightness;hardness=e.hardness;moving=e.moving;}}
 static final class Fungus{final int cell;final double hue,cap,mycelium,health;Fungus(Lake.Fungus f){cell=f.cell;hue=f.hue;cap=f.cap;mycelium=f.mycelium;health=f.health;}}
 static final class Organism{
 final long id;final double x,y,height,heading,phase,radius,mass,hue,bodyAspect,eyeFraction,lensShape,mouthOpen,mouthSize,tail,tailAmplitude,limbFlex,limbLength,red,green,blue,eyeGain,eyeType,colors,contrast,field;final int limbCount;final Lake.SoundPulse lastEmission;
 Organism(Lake l,Lake.Organism c){id=c.id;x=c.x;y=c.y;height=l.renderHeight(c);heading=c.heading;phase=c.phase;radius=c.radius;mass=c.mass;hue=c.hue;bodyAspect=c.bodyAspect;eyeFraction=c.eyeFraction;lensShape=c.lensShape;mouthOpen=c.mouthOpen;mouthSize=c.mouthSize;tail=c.tail;tailAmplitude=c.tailAmplitude;limbFlex=c.limbFlex;limbLength=c.limbLength;red=c.red;green=c.green;blue=c.blue;eyeGain=c.eyeGain;eyeType=c.eyeType;colors=c.colors;contrast=c.contrast;field=c.field;limbCount=c.limbs();lastEmission=c.lastEmission;}
 int limbs(){return limbCount;}
 }
}
