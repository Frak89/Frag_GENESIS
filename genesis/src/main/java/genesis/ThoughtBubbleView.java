package genesis;
import android.content.Context;
import android.graphics.*;
import android.text.*;
import android.view.View;
import android.opengl.Matrix;
public final class ThoughtBubbleView extends View {
 private final Paint p=new Paint(3);private final TextPaint tp=new TextPaint(3);
 private final float[] model=new float[16],proj=new float[16],pv=new float[16],pt=new float[4],clip=new float[4];
 private float x,z,yaw,pitch,altitude,renderHeight;private boolean local;private int radius;private long id=-1;private String concrete="",abstractText="";
 public ThoughtBubbleView(Context c){super(c);setClickable(false);setFocusable(false);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
 public void update(Lake.Organism c,float yaw,float pitch,boolean local,int radius,float renderHeight){this.local=local;this.radius=radius;this.renderHeight=renderHeight;this.yaw=yaw;this.pitch=pitch;if(c==null){id=-1;}else{id=c.id;x=(float)c.x;z=(float)c.y;altitude=(float)c.altitude;concrete=Lake.perception(c);abstractText=c.association.describe();}invalidate();}
 public void updateSnapshot(RenderFrame.Organism c,String concrete,String association,float yaw,float pitch,boolean local,int radius){this.local=local;this.radius=radius;this.yaw=yaw;this.pitch=pitch;if(c==null){id=-1;}else{id=c.id;x=(float)c.x;z=(float)c.y;renderHeight=(float)c.height;this.concrete=concrete;abstractText=association;}invalidate();}
 @Override protected void onDraw(Canvas canvas){super.onDraw(canvas);if(id<0||getWidth()<40||getHeight()<40)return;float width=getWidth(),height=getHeight(),density=getResources().getDisplayMetrics().density;
  float dist=local?radius*1.6f:84,tx=local?x:48,tz=local?z:48,ty=local?renderHeight:0;float cx=tx+(float)(dist*Math.cos(yaw)*Math.cos(pitch)),cy=ty+(float)(dist*Math.sin(pitch))+5,cz=tz+(float)(dist*Math.sin(yaw)*Math.cos(pitch));
  Matrix.setLookAtM(model,0,cx,cy,cz,tx,ty,tz,0,1,0);Matrix.perspectiveM(proj,0,48,width/height,.06f,300);Matrix.multiplyMM(pv,0,proj,0,model,0);pt[0]=x;pt[1]=renderHeight+1.1f;pt[2]=z;pt[3]=1;Matrix.multiplyMV(clip,0,pv,0,pt,0);
  boolean visible=clip[3]>0&&Math.abs(clip[0])<=clip[3]&&Math.abs(clip[1])<=clip[3];
  float anchorX=visible?(clip[0]/clip[3]*.5f+.5f)*width:width/2,anchorY=visible?(.5f-clip[1]/clip[3]*.5f)*height:height*.15f;
  float margin=4*density,pad=6*density,bw=Math.min(width-2*margin,250*density);
  tp.setColor(0xff102b35);tp.setTextSize(10*density);String message="#"+id+" · Lettura neurale"+(visible?"":" (fuori campo)")+"\nCONCRETO: "+concrete+"\nASSOCIAZIONE: "+abstractText;
  StaticLayout layout=StaticLayout.Builder.obtain(message,0,message.length(),tp,Math.max(1,(int)(bw-2*pad))).setAlignment(Layout.Alignment.ALIGN_NORMAL).setIncludePad(false).build();
  float bh=layout.getHeight()+2*pad;float left=Math.max(margin,Math.min(width-bw-margin,anchorX-bw/2));float top=Math.max(margin,Math.min(height-bh-margin,anchorY-bh-12*density));
  p.setStyle(Paint.Style.FILL);p.setColor(0xf2e5faf9);canvas.drawRoundRect(left,top,left+bw,top+bh,8*density,8*density,p);
  if(visible){float base=Math.max(left+10*density,Math.min(left+bw-10*density,anchorX));float edge=anchorY>=top+bh?top+bh:top;Path tail=new Path();tail.moveTo(base-5*density,edge);tail.lineTo(base+5*density,edge);tail.lineTo(anchorX,anchorY);tail.close();canvas.drawPath(tail,p);}
  canvas.save();canvas.translate(left+pad,top+pad);layout.draw(canvas);canvas.restore();
 }
}
