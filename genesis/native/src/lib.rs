use jni::{objects::{JClass,JDoubleArray}, JNIEnv};
fn read(env:&mut JNIEnv,a:&JDoubleArray)->Option<Vec<f64>> {let mut v=vec![0.;env.get_array_length(a).ok()? as usize];env.get_double_array_region(a,0,&mut v).ok()?;Some(v)}
fn fwd(s:&[f64],i:&[f64],w:&[f64],r:&[f64])->Vec<f64>{
 let n=s.len();let m=i.len();(0..n).map(|k|{let a=w[k*m..(k+1)*m].iter().zip(i).map(|(x,y)|x*y).sum::<f64>();let b=r[k*n..(k+1)*n].iter().zip(s).map(|(x,y)|x*y).sum::<f64>();(a+b).tanh()}).collect()
}
#[no_mangle] pub extern "system" fn Java_genesis_NativeCore_forward(mut e:JNIEnv,_:JClass,s:JDoubleArray,i:JDoubleArray,w:JDoubleArray,r:JDoubleArray,out:JDoubleArray){
 if let (Some(s),Some(i),Some(w),Some(r))=(read(&mut e,&s),read(&mut e,&i),read(&mut e,&w),read(&mut e,&r)){if w.len()==s.len()*i.len()&&r.len()==s.len()*s.len(){let _=e.set_double_array_region(&out,0,&fwd(&s,&i,&w,&r));}}
}
#[no_mangle] pub extern "system" fn Java_genesis_NativeCore_learn(mut e:JNIEnv,_:JClass,s:JDoubleArray,old:JDoubleArray,i:JDoubleArray,w:JDoubleArray,r:JDoubleArray,reward:f64){
 if let (Some(s),Some(old),Some(i),Some(mut ww),Some(mut rr))=(read(&mut e,&s),read(&mut e,&old),read(&mut e,&i),read(&mut e,&w),read(&mut e,&r)){let n=s.len();let m=i.len();if old.len()!=n||ww.len()!=n*m||rr.len()!=n*n{return;}for k in 0..n{for j in 0..m{let a=k*m+j;ww[a]=(ww[a]+0.006*reward*s[k]*i[j]).clamp(-2.,2.);}for j in 0..n{let a=k*n+j;rr[a]=(rr[a]+0.001*reward*s[k]*old[j]).clamp(-1.,1.);}}let _=e.set_double_array_region(&w,0,&ww);let _=e.set_double_array_region(&r,0,&rr);}
}
#[no_mangle] pub extern "system" fn Java_genesis_NativeCore_metabolism(_:JNIEnv,_:JClass,eaten:f64,digestion:f64,oxygen:f64,dt:f64,n:i32,thrust:f64,stress:f64)->f64{eaten*digestion*(oxygen/5.).clamp(0.,1.)-dt*(0.045+0.002*n as f64+0.11*thrust.abs()+stress)}
#[cfg(test)]mod tests{use super::*;#[test]fn blank(){assert_eq!(fwd(&[0.,0.],&[0.],&[1.,2.],&[0.;4]),vec![0.,0.]);}}
