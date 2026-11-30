package genesis;
import android.content.Context;
import android.graphics.*;
import android.view.View;
import java.util.*;
final class ConceptView extends View{
 final long[] hits,pairs;final long samples;final Paint p=new Paint(3);
 ConceptView(Context ctx,long[] h,long[] q,long n){super(ctx);hits=h;pairs=q;samples=n;setContentDescription("Grafo delle co-occorrenze sensoriali misurate");}
 @Override protected void onDraw(Canvas c){super.onDraw(c);c.drawColor(0xff102733);int n=hits.length;float cx=getWidth()/2f,cy=getHeight()/2f,r=Math.min(cx,cy)*.68f;float[] x=new float[n],y=new float[n];for(int i=0;i<n;i++){double a=2*Math.PI*i/n-Math.PI/2;x[i]=cx+r*(float)Math.cos(a);y[i]=cy+r*(float)Math.sin(a);}ArrayList<int[]> links=new ArrayList<>();for(int i=0;i<n;i++)for(int j=i+1;j<n;j++)if(pairs[i*n+j]>=5&&lift(i,j)>1.05)links.add(new int[]{i,j});links.sort((a,b)->Double.compare(lift(b[0],b[1]),lift(a[0],a[1])));for(int[] a:links.subList(0,Math.min(12,links.size()))){p.setColor(0xff51b6ad);p.setAlpha(160);p.setStrokeWidth((float)Math.min(7,1+lift(a[0],a[1])));c.drawLine(x[a[0]],y[a[0]],x[a[1]],y[a[1]],p);}p.setAlpha(255);p.setTextAlign(Paint.Align.CENTER);p.setTextSize(Math.max(8,Math.min(14,getWidth()/31f)));for(int i=0;i<n;i++){p.setColor(hits[i]>0?0xff3d8b88:0xff43545c);c.drawCircle(x[i],y[i],5+(samples==0?0:8*(float)Math.sqrt(hits[i]/(double)samples)),p);p.setColor(0xffdaeeed);float tx=cx+(x[i]-cx)*1.25f,ty=cy+(y[i]-cy)*1.25f+4;c.drawText(Research.LABELS[i],Math.max(p.measureText(Research.LABELS[i])/2,Math.min(getWidth()-p.measureText(Research.LABELS[i])/2,tx)),ty,p);}p.setColor(0xff9dcac8);c.drawText("Campioni "+samples,cx,cy,p);}
 double lift(int i,int j){return hits[i]==0||hits[j]==0?0:pairs[i*hits.length+j]*(double)samples/(hits[i]*(double)hits[j]);}
}
