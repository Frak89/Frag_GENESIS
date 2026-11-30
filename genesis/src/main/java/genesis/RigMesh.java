package genesis;
import java.util.*;

// Closed tubular body/tail surface plus individually closed appendage tubes.
// The same procedural shape is used for preview and the GLTF bind pose.
final class RigMesh {
 final float[] positions,normals,weights;final short[] joints,indices;
 static final int SIDES=16;
 static final class Ring{final float[] center;final double rY,rZ;final int a,b;final float blend;Ring(float[] center,double y,double z,int a,int b,float blend){this.center=center;rY=y;rZ=z;this.a=a;this.b=b;this.blend=blend;}}
 static float[] v(double x,double y,double z){return new float[]{(float)x,(float)y,(float)z};}
 static float[] sub(float[] a,float[] b){return v(a[0]-b[0],a[1]-b[1],a[2]-b[2]);}
 static float[] cross(float[] a,float[] b){return v(a[1]*b[2]-a[2]*b[1],a[2]*b[0]-a[0]*b[2],a[0]*b[1]-a[1]*b[0]);}
 static float[] norm(float[] a){double d=Math.sqrt(a[0]*a[0]+a[1]*a[1]+a[2]*a[2]);return d<1e-8?v(1,0,0):v(a[0]/d,a[1]/d,a[2]/d);}
 static final class Builder{final int SIDES;Builder(int quality){SIDES=new int[]{8,16,40}[quality];}
  final ArrayList<Float> p=new ArrayList<>(),n=new ArrayList<>(),w=new ArrayList<>();final ArrayList<Short> j=new ArrayList<>(),ix=new ArrayList<>();
  int vertex(float[] a,float[] normal,Ring ring){int k=p.size()/3;for(float x:a)p.add(x);for(float x:normal)n.add(x);j.add((short)ring.a);j.add((short)ring.b);j.add((short)0);j.add((short)0);w.add(1-ring.blend);w.add(ring.blend);w.add(0f);w.add(0f);return k;}
  void tri(int a,int b,int c){ix.add((short)a);ix.add((short)b);ix.add((short)c);}
  void tube(ArrayList<Ring> rings){int start=p.size()/3;for(int k=0;k<rings.size();k++){Ring r=rings.get(k);float[] t=norm(sub(rings.get(Math.min(k+1,rings.size()-1)).center,rings.get(Math.max(k-1,0)).center));float[] z=norm(cross(t,Math.abs(t[1])>.98?v(1,0,0):v(0,1,0))),y=norm(cross(t,z));for(int a=0;a<SIDES;a++){double angle=2*Math.PI*a/SIDES,c=Math.cos(angle),s=Math.sin(angle);float[] pos=v(r.center[0]+z[0]*c*r.rZ+y[0]*s*r.rY,r.center[1]+z[1]*c*r.rZ+y[1]*s*r.rY,r.center[2]+z[2]*c*r.rZ+y[2]*s*r.rY);float[] normal=norm(v(z[0]*c/Math.max(.001,r.rZ)+y[0]*s/Math.max(.001,r.rY),z[1]*c/Math.max(.001,r.rZ)+y[1]*s/Math.max(.001,r.rY),z[2]*c/Math.max(.001,r.rZ)+y[2]*s/Math.max(.001,r.rY)));vertex(pos,normal,r);}
  if(k>0)for(int a=0;a<SIDES;a++){int b=(a+1)%SIDES,prev=start+(k-1)*SIDES,next=start+k*SIDES;tri(prev+a,prev+b,next+b);tri(prev+a,next+b,next+a);}}
  Ring first=rings.get(0),last=rings.get(rings.size()-1);int cap1=vertex(first.center,norm(sub(first.center,rings.get(1).center)),first),cap2=vertex(last.center,norm(sub(last.center,rings.get(rings.size()-2).center)),last);int end=start+(rings.size()-1)*SIDES;for(int a=0;a<SIDES;a++){int b=(a+1)%SIDES;tri(cap1,start+b,start+a);tri(cap2,end+a,end+b);}}
  float[] floats(ArrayList<Float> a){float[] out=new float[a.size()];for(int i=0;i<out.length;i++)out[i]=a.get(i);return out;}
  short[] shorts(ArrayList<Short> a){short[] out=new short[a.size()];for(int i=0;i<out.length;i++)out[i]=a.get(i);return out;}
 }
 RigMesh(EvolvedModel model,ArrayList<EvolvedModel.Part> parts){this(model,parts,1);}RigMesh(EvolvedModel model,ArrayList<EvolvedModel.Part> parts,int quality){Builder b=new Builder(quality);ArrayList<Ring> body=new ArrayList<>();double r=model.radius;int rows=new int[]{6,12,32}[quality];for(int i=0;i<=rows;i++){double theta=.035+(Math.PI-.67)*i/rows;double x=r*model.aspect*Math.cos(theta),rad=Math.max(.003,r*Math.sin(theta));body.add(new Ring(v(x,0,0),rad*.8,rad,0,i==rows?1:0,i==rows?.18f:0));}
 for(int i=3;i<13;i++){EvolvedModel.Part p=parts.get(i);double s=p.scale[1];body.add(new Ring(p.pos,s,s*.8,i-2,Math.max(0,i-3),.25f));}b.tube(body);
 for(int first=13;first<parts.size();first+=4){ArrayList<Ring> limb=new ArrayList<>();EvolvedModel.Part p=parts.get(first);int pair=(first-13)/8,side=((first-13)/4)%2==0?-1:1;limb.add(new Ring(v(r*(.45-pair*.35),0,side*r*.55),r*.16,r*.16,0,first-2,.15f));for(int j=first;j<Math.min(first+4,parts.size());j++){double s=r*(.14-.02*(j-first));limb.add(new Ring(parts.get(j).pos,s,s,j-2,j==first?0:j-3,.25f));}b.tube(limb);}
 positions=b.floats(b.p);normals=b.floats(b.n);weights=b.floats(b.w);joints=b.shorts(b.j);indices=b.shorts(b.ix);
 if(positions.length/3*4!=weights.length||joints.length!=weights.length)throw new IllegalStateException("Skin buffers");for(short index:indices)if((index&65535)>=positions.length/3)throw new IllegalStateException("Skin index");
 }
 static int parent(int part){return part==3||part>=13&&(part-13)%4==0?0:part-3;}
 static float[] jointPosition(ArrayList<EvolvedModel.Part> parts,int joint){return joint==0?v(0,0,0):parts.get(joint+2).pos;}
 static float[] local(ArrayList<EvolvedModel.Part> parts,int part){return sub(parts.get(part).pos,jointPosition(parts,parent(part)));}
}
