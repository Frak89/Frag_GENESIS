package genesis;
/** Deterministic decorative sediment relief. Does not change the biological floor. */
final class SeabedMesh{
 final float[] positions,colors;
 SeabedMesh(int quality){int n=new int[]{24,48,64}[quality];positions=new float[n*n*18];colors=new float[n*n*24];int p=0,k=0;double step=96.0/n;for(int z=0;z<n;z++)for(int x=0;x<n;x++)for(int c:new int[]{0,2,1,0,3,2}){double a=(x+((c==1||c==2)?1:0))*step,b=(z+(c>=2?1:0))*step,r=Math.sin(a*1.6+b*.45+.9*Math.sin(b*.22)),stone=Math.sin(a*.41)*Math.cos(b*.34),sand=.55+.19*r+.16*stone+.07*Math.sin(a*3.1+b*4.3);positions[p++]=(float)a;positions[p++]=(float)(-.28+.10*r+.11*stone);positions[p++]=(float)b;colors[k++]=(float)(.65*sand+.13);colors[k++]=(float)(.55*sand+.12);colors[k++]=(float)(.37*sand+.09);colors[k++]=1;}}
}
