package genesis;
import android.content.Context;
import android.graphics.Color;
import android.opengl.*;
import android.view.*;
import android.os.SystemClock;
import java.nio.*;
import javax.microedition.khronos.opengles.GL10;
import javax.microedition.khronos.egl.EGLConfig;
final class ModelViewer extends GLSurfaceView implements GLSurfaceView.Renderer {
 final EvolvedModel model;final EvolvedModel.Geometry geo=new EvolvedModel.Geometry();FloatBuffer positions,normals;ShortBuffer indices;int width,height;volatile float yaw=.6f,pitch=.3f,zoom=1;volatile boolean animated=true;volatile int mode=0;float downX,downY;double elapsed;long last;
 ModelViewer(Context ctx,EvolvedModel model){super(ctx);this.model=model;setEGLContextClientVersion(1);setEGLConfigChooser(8,8,8,0,16,0);setRenderer(this);setRenderMode(RENDERMODE_WHEN_DIRTY);}
 static FloatBuffer buffer(float[] a){FloatBuffer f=ByteBuffer.allocateDirect(a.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer();f.put(a).position(0);return f;}
 public void onSurfaceCreated(GL10 gl,EGLConfig config){positions=buffer(geo.positions);normals=buffer(geo.normals);indices=ByteBuffer.allocateDirect(geo.indices.length*2).order(ByteOrder.nativeOrder()).asShortBuffer();indices.put(geo.indices).position(0);gl.glEnable(GL10.GL_DEPTH_TEST);gl.glEnable(GL10.GL_LIGHTING);gl.glEnable(GL10.GL_LIGHT0);gl.glEnable(GL10.GL_NORMALIZE);gl.glEnable(GL10.GL_COLOR_MATERIAL);gl.glEnableClientState(GL10.GL_VERTEX_ARRAY);gl.glEnableClientState(GL10.GL_NORMAL_ARRAY);gl.glLightfv(GL10.GL_LIGHT0,GL10.GL_AMBIENT,new float[]{.35f,.35f,.35f,1},0);gl.glLightfv(GL10.GL_LIGHT0,GL10.GL_DIFFUSE,new float[]{.85f,.85f,.85f,1},0);}
 public void onSurfaceChanged(GL10 gl,int w,int h){width=w;height=h;gl.glViewport(0,0,w,h);}
 public void onDrawFrame(GL10 gl){if(width==0||height==0)return;long now=SystemClock.uptimeMillis();if(animated&&last>0)elapsed+=Math.min(.1,(now-last)/1000.);last=now;gl.glClearColor(.035f,.09f,.12f,1);gl.glClear(GL10.GL_COLOR_BUFFER_BIT|GL10.GL_DEPTH_BUFFER_BIT);gl.glMatrixMode(GL10.GL_PROJECTION);gl.glLoadIdentity();GLU.gluPerspective(gl,40,width/(float)height,.01f,200);gl.glMatrixMode(GL10.GL_MODELVIEW);gl.glLoadIdentity();float d=(float)(model.extent()*2.2/zoom);float cx=(float)(-model.tail*.35);GLU.gluLookAt(gl,cx+d*(float)(Math.cos(yaw)*Math.cos(pitch)),d*(float)Math.sin(pitch),d*(float)(Math.sin(yaw)*Math.cos(pitch)),cx,0,0,0,1,0);gl.glLightfv(GL10.GL_LIGHT0,GL10.GL_POSITION,new float[]{2,5,4,0},0);positions.position(0);normals.position(0);gl.glVertexPointer(3,GL10.GL_FLOAT,0,positions);gl.glNormalPointer(GL10.GL_FLOAT,0,normals);for(EvolvedModel.Part p:model.parts(model.phaseAt(elapsed,mode),mode)){int color=model.material(p.mat);gl.glColor4f(Color.red(color)/255f,Color.green(color)/255f,Color.blue(color)/255f,1);gl.glPushMatrix();gl.glTranslatef(p.pos[0],p.pos[1],p.pos[2]);gl.glScalef(p.scale[0],p.scale[1],p.scale[2]);indices.position(0);gl.glDrawElements(GL10.GL_TRIANGLES,geo.indices.length,GL10.GL_UNSIGNED_SHORT,indices);gl.glPopMatrix();}}
 @Override public boolean onTouchEvent(MotionEvent e){if(e.getActionMasked()==MotionEvent.ACTION_DOWN){downX=e.getX();downY=e.getY();return true;}if(e.getActionMasked()==MotionEvent.ACTION_MOVE){yaw+=(e.getX()-downX)*.012f;pitch=Math.max(-1.4f,Math.min(1.4f,pitch+(e.getY()-downY)*.012f));downX=e.getX();downY=e.getY();requestRender();return true;}return true;}
}
