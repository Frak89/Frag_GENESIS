package genesis;
import java.nio.*;
import javax.microedition.khronos.opengles.GL10;
/** Small scenery meshes packed into a single draw. No per-object GL state changes. */
final class SceneBatch{
 final FloatBuffer vertices=ByteBuffer.allocateDirect(32768*3*4).order(ByteOrder.nativeOrder()).asFloatBuffer(),colors=ByteBuffer.allocateDirect(32768*4*4).order(ByteOrder.nativeOrder()).asFloatBuffer();
 static final float[] P={0,1,0, 1,0,0, 0,0,1, -1,0,0, 0,0,-1, 0,-1,0};
 static final int[] IX={0,2,1,0,3,2,0,4,3,0,1,4,5,1,2,5,2,3,5,3,4,5,4,1};
 int count;
 void clear(){vertices.clear();colors.clear();count=0;}
 void add(double x,double y,double z,double sx,double sy,double sz,int rgb,float gain){if(vertices.remaining()<72)return;float r=Math.min(1,((rgb>>16)&255)/255f*gain),g=Math.min(1,((rgb>>8)&255)/255f*gain),b=Math.min(1,(rgb&255)/255f*gain);for(int i:IX){int k=i*3;vertices.put((float)(x+sx*P[k])).put((float)(y+sy*P[k+1])).put((float)(z+sz*P[k+2]));float shade=P[k+1]>.5f?1:P[k+1]<-.5f?.65f:.85f;colors.put(r*shade).put(g*shade).put(b*shade).put(1);count++;}}
 void draw(GL10 gl){if(count==0)return;vertices.position(0);colors.position(0);gl.glDisable(GL10.GL_LIGHTING);gl.glEnableClientState(GL10.GL_COLOR_ARRAY);gl.glVertexPointer(3,GL10.GL_FLOAT,0,vertices);gl.glColorPointer(4,GL10.GL_FLOAT,0,colors);gl.glDrawArrays(GL10.GL_TRIANGLES,0,count);gl.glDisableClientState(GL10.GL_COLOR_ARRAY);}
}
