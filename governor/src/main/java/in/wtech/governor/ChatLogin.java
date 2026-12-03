package in.wtech.governor;

import android.app.Activity;
import android.content.*;
import android.net.Uri;
import android.util.Base64;
import org.json.*;
import java.net.*;
import java.io.*;
import java.security.*;
import java.security.spec.*;
import java.math.BigInteger;
import java.util.*;
import static java.nio.charset.StandardCharsets.*;

final class ChatLogin {
    static final String issuer="https://auth.openai.com", resource="https://api.openai.com/v1";
    static String random(){ byte[] b=new byte[32];new SecureRandom().nextBytes(b);return encode(b); }
    static String encode(byte[] b){return Base64.encodeToString(b,11);}
    static byte[] decode(String s){return Base64.decode(s,11);}
    static Models signIn(Activity app) throws Exception {
        SharedPreferences prefs=app.getSharedPreferences("registration",0);
        String host=prefs.getString("host",null);
        if(host==null){host="urn:uuid:"+UUID.randomUUID();prefs.edit().putString("host",host).commit();}
        String previous=prefs.getString("client",null), state=random(),nonce=random(),verifier=random();
        try(ServerSocket server=new ServerSocket(0,2,InetAddress.getByName("127.0.0.1"))){
            server.setSoTimeout(180000);
            String redirect="http://127.0.0.1:"+server.getLocalPort()+"/auth/callback";
            Uri.Builder query=Uri.parse(issuer+"/api/accounts/authorize").buildUpon()
                .appendQueryParameter("client_id",previous==null?"dynamic_agent_client":previous)
                .appendQueryParameter("ext_agent_host_id",host).appendQueryParameter("response_type","code")
                .appendQueryParameter("redirect_uri",redirect).appendQueryParameter("scope","openid profile email offline_access resource.invoke chatgpt.tokens.use.direct")
                .appendQueryParameter("resource",resource).appendQueryParameter("state",state).appendQueryParameter("nonce",nonce)
                .appendQueryParameter("code_challenge_method","S256").appendQueryParameter("code_challenge",encode(MessageDigest.getInstance("SHA-256").digest(verifier.getBytes(US_ASCII))));
            if(previous==null)query.appendQueryParameter("agent_name_hint","Agent Governor");
            app.runOnUiThread(()->app.startActivity(new Intent(Intent.ACTION_VIEW,query.build())));
            Uri callback;
            try(Socket socket=server.accept()){
                socket.setSoTimeout(5000);
                BufferedReader in=new BufferedReader(new InputStreamReader(socket.getInputStream(),US_ASCII));
                String first=in.readLine();if(first==null||!first.startsWith("GET /auth/callback?"))throw new IOException("Invalid callback");
                callback=Uri.parse("http://127.0.0.1"+first.split(" ")[1]);
                if(!state.equals(callback.getQueryParameter("state")))throw new IOException("Login state mismatch");
                socket.getOutputStream().write("HTTP/1.0 200 OK\r\nContent-Type: text/plain\r\nCache-Control: no-store\r\n\r\nReturn to Agent Governor.".getBytes(US_ASCII));
            }
            String id=callback.getQueryParameter("client_id"),code=callback.getQueryParameter("code");
            if(id==null)id=previous;
            if(code==null||id==null||id.equals("dynamic_agent_client")||(previous!=null&&!id.equals(previous)))throw new IOException("ChatGPT login incomplete");
            String form=new Uri.Builder().appendQueryParameter("grant_type","authorization_code").appendQueryParameter("client_id",id)
                .appendQueryParameter("code",code).appendQueryParameter("redirect_uri",redirect).appendQueryParameter("code_verifier",verifier)
                .appendQueryParameter("resource",resource).build().getEncodedQuery();
            JSONObject tokens=new JSONObject(Models.http(issuer+"/api/accounts/oauth/token",null,null,"application/x-www-form-urlencoded",form));
            String sub=validate(tokens.getString("id_token"),id,nonce);
            if(previous!=null&&!sub.equals(prefs.getString("subject","")))throw new IOException("Account changed");
            if(!Arrays.asList(tokens.getString("scope").split(" ")).contains("chatgpt.tokens.use.direct"))throw new IOException("Plan permission required");
            prefs.edit().putString("client",id).putString("subject",sub).apply();
            return Models.connect(false,tokens.getString("access_token"),"");
        }
    }
    static String validate(String jwt,String id,String nonce)throws Exception{
        String[] p=jwt.split("\\.");if(p.length!=3)throw new IOException("Invalid ID token");
        JSONObject header=new JSONObject(new String(decode(p[0]),UTF_8));
        if(!"RS256".equals(header.optString("alg")))throw new IOException("Unexpected signature");
        JSONObject config=new JSONObject(Models.http(issuer+"/.well-known/openid-configuration",null,null,null,null));
        URL url=new URL(config.getString("jwks_uri"));
        if(!url.getProtocol().equals("https")||!config.getString("issuer").equals(issuer))throw new IOException("Invalid issuer metadata");
        JSONArray keys=new JSONObject(Models.http(url.toString(),null,null,null,null)).getJSONArray("keys");
        for(int i=0;i<keys.length();i++){
            JSONObject k=keys.getJSONObject(i);if(!header.getString("kid").equals(k.optString("kid"))||!"RSA".equals(k.optString("kty")))continue;
            Signature sig=Signature.getInstance("SHA256withRSA");
            sig.initVerify(KeyFactory.getInstance("RSA").generatePublic(new RSAPublicKeySpec(new BigInteger(1,decode(k.getString("n"))),new BigInteger(1,decode(k.getString("e"))))));
            sig.update((p[0]+"."+p[1]).getBytes(US_ASCII));if(!sig.verify(decode(p[2])))break;
            JSONObject claims=new JSONObject(new String(decode(p[1]),UTF_8));
            if(issuer.equals(claims.optString("iss")) && id.equals(claims.optString("aud")) && nonce.equals(claims.optString("nonce")) && claims.getLong("exp")>System.currentTimeMillis()/1000)return claims.getString("sub");
        }
        throw new IOException("ID token verification failed");
    }
}
