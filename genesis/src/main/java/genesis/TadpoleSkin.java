package genesis;
final class TadpoleSkin{
 static double clamp(double x){return Math.max(0,Math.min(1,x));}
 static int tint(int rgb,double y,double x,double z,long id){double d=clamp((y+1)*.5),m=.5+.5*Math.sin(x*17+z*13+id*.37)*Math.sin(z*21-y*16+id*.71),k=(1.03-.53*d)*(.76+.24*m),belly=Math.pow(1-d,3)*.35;return 0xff000000|((int)Math.round(255*clamp(((rgb>>16)&255)/255.*k+belly*.88))<<16)|((int)Math.round(255*clamp(((rgb>>8)&255)/255.*k+belly*.82))<<8)|(int)Math.round(255*clamp((rgb&255)/255.*k+belly*.65));}
 static float linear(float v){return v<=.04045f?v/12.92f:(float)Math.pow((v+.055f)/1.055f,2.4);}
 static float[] colors(float[] positions,int rgb,double radius,long id,boolean linear){float[] out=new float[positions.length/3*4];double r=Math.max(.001,radius);for(int i=0,j=0;i<positions.length;i+=3){int c=tint(rgb,positions[i+1]/r,positions[i]/r,positions[i+2]/r,id);for(int sh=16;sh>=0;sh-=8){float x=((c>>sh)&255)/255f;out[j++]=linear?linear(x):x;}out[j++]=1;}return out;}
}
