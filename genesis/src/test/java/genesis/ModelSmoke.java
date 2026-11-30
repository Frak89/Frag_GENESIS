package genesis;
import java.nio.*;
import org.json.*;
public final class ModelSmoke{
 static void check(boolean b){if(!b)throw new AssertionError("GLB smoke check");}
 public static void main(String[] args)throws Exception{Lake l=new Lake(8);Lake.Organism c=l.population.get(0);c.limbGene=4;c.age=2;c.mass=1.5;c.developmentDays=.01;c.bodyAspect=2.5;
 EvolvedModel model=new EvolvedModel(c);RigMesh skin=new RigMesh(model,model.parts(model.phase,0));check(skin.positions.length>0&&skin.indices.length>0);for(int i=0;i<skin.weights.length;i+=4){float sum=0;for(int j=0;j<4;j++){sum+=skin.weights[i+j];check((skin.joints[i+j]&65535)<model.parts(model.phase,0).size()-2);}check(Math.abs(sum-1)<1e-5);}
 byte[] bytes=model.glb();ByteBuffer buf=ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);check(buf.getInt()==0x46546c67&&buf.getInt()==2&&buf.getInt()==bytes.length);int size=buf.getInt();check(buf.getInt()==0x4e4f534a);byte[] json=new byte[size];buf.get(json);JSONObject g=new JSONObject(new String(json,java.nio.charset.StandardCharsets.UTF_8));check(g.getJSONArray("skins").length()==1&&g.getJSONArray("animations").length()>=2);int binary=buf.getInt();check(buf.getInt()==0x004e4942&&binary==buf.remaining());JSONArray views=g.getJSONArray("bufferViews");for(int i=0;i<views.length();i++){JSONObject v=views.getJSONObject(i);check(v.getInt("byteOffset")%4==0&&v.getInt("byteOffset")+v.getInt("byteLength")<=binary);}Research.Stage stage=new Research.Stage(l,c,"test");check(new EvolvedModel(stage).glb().length>0);System.out.println("GENESIS GLB checks passed");}
}
