package genesis;
final class NativeCore{
 static final boolean READY;static{boolean v;try{System.loadLibrary("genesis_core");v=true;}catch(UnsatisfiedLinkError e){v=false;}READY=v;}
 static native void forward(double[] s,double[] in,double[] w,double[] r,double[] out);
 static native void learn(double[] s,double[] old,double[] in,double[] w,double[] r,double reward);
 static native double metabolism(double eaten,double digestion,double oxygen,double dt,int n,double thrust,double stress);
 static double[] flatten(double[][] x){int k=0;double[] a=new double[x.length*x[0].length];for(double[] row:x)for(double v:row)a[k++]=v;return a;}
 static void unpack(double[] a,double[][] x){int k=0;for(double[] row:x)for(int j=0;j<row.length;j++)row[j]=a[k++];}
 static void compute(Lake.Organism c,double[] in,double[] old){for(int i=0;i<c.n;i++){double sum=0;for(int j=0;j<in.length;j++)sum+=c.w[i][j]*in[j];for(int j=0;j<c.sources[i].length;j++)sum+=c.weights[i][j]*old[c.sources[i][j]];c.state[i]=Math.tanh(sum+.06*c.shortMemory[i]+.02*c.longMemory[i]);c.shortMemory[i]+=.15*(c.state[i]-c.shortMemory[i]);c.longMemory[i]+=.002*(c.state[i]-c.longMemory[i]);}}
 static void plasticity(Lake.Organism c,double[] in,double[] old,double reward){for(int i=0;i<c.n;i++){for(int j=0;j<in.length;j++)c.w[i][j]=Lake.clamp(c.w[i][j]+.006*reward*c.state[i]*in[j],-2,2);for(int j=0;j<c.sources[i].length;j++)c.weights[i][j]=(float)Lake.clamp(c.weights[i][j]+.001*reward*c.state[i]*old[c.sources[i][j]],-1,1);}}
 static double energy(double e,double d,double o,double dt,int n,double t,double s){return READY?metabolism(e,d,o,dt,n,t,s):e*d*Lake.clamp(o/5,0,1)-dt*(.045+.002*n+.11*Math.abs(t)+s);}
}
