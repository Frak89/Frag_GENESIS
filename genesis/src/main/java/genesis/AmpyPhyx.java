package genesis;
import java.util.*;
/** AmpyPhyx: bounded position-based collision solver with damped impulses.
 * Compound sphere proxies approximate a body and its moving tail, not exact mesh collisions. */
final class AmpyPhyx {
 static final int COUNT=6;
 static double radius(Lake.Organism c){return c.radius*Math.cbrt(Math.max(.01,c.mass));}
 static final class Shape {
  final Lake.Organism c; final double[] x=new double[COUNT],y=new double[COUNT],z=new double[COUNT],r=new double[COUNT];double bound;
  Shape(Lake.Organism c){this.c=c;update();}
  void update(){double rad=radius(c),a=Math.max(.5,c.bodyAspect),cos=Math.cos(c.heading),sin=Math.sin(c.heading);bound=rad*(a+1)+c.tail;for(int i=0;i<3;i++){double f=(i-1)*Math.max(0,a-1)*rad;x[i]=f*cos;y[i]=f*sin;z[i]=0;r[i]=rad*(i==1?1:.82);}double tx=-rad*a,tz=0;for(int j=1;j<=9;j++){double bend=c.tailAmplitude*Math.sin(c.phase-j*.63)*j/10;tx-=Math.cos(bend)*c.tail/10;tz+=Math.sin(bend)*c.tail/10;if(j%3==0){int i=2+j/3;x[i]=tx*cos-tz*sin;y[i]=tx*sin+tz*cos;z[i]=0;r[i]=rad*(.45*(1-j/11.)+.07)+c.tail*.12;}}}
 }
 static void move(Lake l,Lake.Organism c,double dx,double dy,double dz){double nx=Lake.wrap(c.x+dx),ny=Lake.wrap(c.y+dy);if(l.landAt(nx,ny)==c.onLand){c.x=nx;c.y=ny;}if(!c.onLand)c.altitude=Lake.clamp(c.altitude+dz/6,0,1);}
 static void impulse(Lake l,Lake.Organism c,double nx,double ny,double nz,double j){c.bounceX=Lake.clamp(c.bounceX+nx*j,-5,5);c.bounceY=Lake.clamp(c.bounceY+ny*j,-5,5);c.bounceZ=Lake.clamp(c.bounceZ+nz*j,-5,5);c.physicsImpact=Math.max(c.physicsImpact,Math.abs(j));}
 static void pair(Lake l,Shape a,Shape b){Lake.Organism c=a.c,d=b.c;double dx=Lake.delta(d.x-c.x),dy=Lake.delta(d.y-c.y),dz=l.renderHeight(d)-l.renderHeight(c),max=a.bound+b.bound;if(dx*dx+dy*dy+dz*dz>max*max)return;double penetration=0,nx=1,ny=0,nz=0;
 for(int i=0;i<COUNT;i++)for(int j=0;j<COUNT;j++){double x=dx+b.x[j]-a.x[i],y=dy+b.y[j]-a.y[i],z=dz+b.z[j]-a.z[i],rr=a.r[i]+b.r[j],ds=x*x+y*y+z*z;if(ds>=rr*rr)continue;double dist=Math.sqrt(ds),p=rr-dist;if(p>penetration){penetration=p;if(dist>1e-8){nx=x/dist;ny=y/dist;nz=z/dist;}else{nx=c.id<d.id?1:-1;ny=nz=0;}}}
 if(penetration<=.005)return;double ma=Math.max(.1,c.mass),mb=Math.max(.1,d.mass),ia=1/ma,ib=1/mb,inv=ia+ib,correction=Math.min(2,Math.max(0,penetration-.005)*.85);move(l,c,-nx*correction*ia/inv,-ny*correction*ia/inv,-nz*correction*ia/inv);move(l,d,nx*correction*ib/inv,ny*correction*ib/inv,nz*correction*ib/inv);
 double vn=(d.vx+d.bounceX-c.vx-c.bounceX)*nx+(d.vy+d.bounceY-c.vy-c.bounceY)*ny+(6*(d.verticalVelocity-c.verticalVelocity)+d.bounceZ-c.bounceZ)*nz;if(vn<0){double j=-(1+l.phyRestitution)*vn/inv;impulse(l,c,-nx,-ny,-nz,j*ia);impulse(l,d,nx,ny,nz,j*ib);}l.phyContacts++;l.phyMaxOverlap=Math.max(l.phyMaxOverlap,penetration);
 }
 static void obstacle(Lake l,Shape a,Lake.WorldEntity e){if(e.hardness<=0)return;Lake.Organism c=a.c;double dx=Lake.delta(e.x-c.x),dy=Lake.delta(e.y-c.y),dz=1+6*e.altitude-l.renderHeight(c),rr=a.bound+e.radius;if(dx*dx+dy*dy+dz*dz>rr*rr)return;double best=0,nx=1,ny=0,nz=0;for(int i=0;i<COUNT;i++){double x=dx-a.x[i],y=dy-a.y[i],z=dz-a.z[i],r=a.r[i]+e.radius,ds=x*x+y*y+z*z;if(ds>=r*r)continue;double d=Math.sqrt(ds),p=r-d;if(p>best){best=p;if(d>1e-8){nx=x/d;ny=y/d;nz=z/d;}}}if(best<=.005)return;double shift=Math.min(2,best*.9*e.hardness),share=e.moving?e.mass/(e.mass+Math.max(.1,c.mass)):1;move(l,c,-nx*shift*share,-ny*shift*share,-nz*shift*share);if(e.moving){e.x=Lake.wrap(e.x+nx*shift*(1-share));e.y=Lake.wrap(e.y+ny*shift*(1-share));e.altitude=Lake.clamp(e.altitude+nz*shift*(1-share)/6,0,1);}double evx=e.moving?e.speed*Math.cos(e.heading):0,evy=e.moving?e.speed*Math.sin(e.heading):0;double vn=(c.vx+c.bounceX-evx)*nx+(c.vy+c.bounceY-evy)*ny+(6*c.verticalVelocity+c.bounceZ)*nz;if(vn>0)impulse(l,c,-nx,-ny,-nz,vn*(1+l.phyRestitution)*e.hardness*share);l.phyContacts++;l.phyMaxOverlap=Math.max(l.phyMaxOverlap,best);}
 static final class Workspace{
 final HashMap<Long,Shape> byId=new HashMap<>();final ArrayList<Shape> shapes=new ArrayList<>();final ArrayList<Lake.WorldEntity>[] obstacles;long epoch;final int[] seen=new int[144];int stamp;
 @SuppressWarnings("unchecked") Workspace(){obstacles=(ArrayList<Lake.WorldEntity>[])new ArrayList[144];for(int i=0;i<144;i++)obstacles[i]=new ArrayList<>();}
 }
 static int cell(double x,double y){return (int)(Lake.wrap(y)/8)*12+(int)(Lake.wrap(x)/8);}
 static void solve(Lake l){l.phyContacts=0;l.phyMaxOverlap=0;if(!l.phyEnabled)return;if(l.phyWorkspace==null)l.phyWorkspace=new Workspace();Workspace w=l.phyWorkspace;w.shapes.clear();double largest=0;for(Lake.Organism c:l.population){Shape shape=w.byId.get(c.id);if(shape==null||shape.c!=c){shape=new Shape(c);w.byId.put(c.id,shape);}else shape.update();w.shapes.add(shape);largest=Math.max(largest,shape.bound);}if(++w.epoch%32==0){HashSet<Long> live=new HashSet<>();for(Shape a:w.shapes)live.add(a.c.id);w.byId.keySet().retainAll(live);}
 for(int pass=0;pass<l.phyIterations;pass++){l.rebuildNeighbors();for(ArrayList<Lake.WorldEntity> bucket:w.obstacles)bucket.clear();double maxObstacle=0;for(Lake.WorldEntity e:l.entities)if(!e.moving&&e.hardness>0){w.obstacles[cell(e.x,e.y)].add(e);maxObstacle=Math.max(maxObstacle,e.radius);}
 for(Shape a:w.shapes){Lake.Organism c=a.c;int reach=Math.min(6,(int)Math.ceil((a.bound+largest)/8)),bucket=l.bucket(c),bx=bucket%12,by=bucket/12;int stamp=++w.stamp;if(stamp==0){Arrays.fill(w.seen,0);stamp=++w.stamp;}for(int y=-reach;y<=reach;y++)for(int x=-reach;x<=reach;x++){int k=Math.floorMod(by+y,12)*12+Math.floorMod(bx+x,12);if(w.seen[k]==stamp)continue;w.seen[k]=stamp;for(Lake.Organism d:l.physicsBucket(k))if(d.id>c.id)pair(l,a,w.byId.get(d.id));}
 int er=Math.min(6,(int)Math.ceil((a.bound+maxObstacle)/8));bucket=l.bucket(c);bx=bucket%12;by=bucket/12;stamp=++w.stamp;if(stamp==0){Arrays.fill(w.seen,0);stamp=++w.stamp;}for(int y=-er;y<=er;y++)for(int x=-er;x<=er;x++){int k=Math.floorMod(by+y,12)*12+Math.floorMod(bx+x,12);if(w.seen[k]==stamp)continue;w.seen[k]=stamp;for(Lake.WorldEntity e:w.obstacles[k])obstacle(l,a,e);}for(Lake.WorldEntity e:l.entities)if(e.moving)obstacle(l,a,e);
 }}}
}
