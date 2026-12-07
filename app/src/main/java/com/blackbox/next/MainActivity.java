package com.blackbox.next;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;
import androidx.core.content.FileProvider;
import java.io.*;

public class MainActivity extends Activity {
    private LinearLayout list;
    private TextView status;
    private static final int PICK_APK = 41;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(0xff0c0e16);
        getWindow().setNavigationBarColor(0xff0c0e16);
        File dir = new File(getFilesDir(), "imported-apks");
        if (!dir.exists()) dir.mkdirs();
        buildUi();
        refresh();
    }

    private int dp(int n) { return (int)(n * getResources().getDisplayMetrics().density); }
    private TextView label(String s, int size, int color) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); return t;
    }
    private Button btn(String s) { Button b = new Button(this); b.setText(s); b.setAllCaps(false); return b; }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout page = new LinearLayout(this); page.setOrientation(1);
        page.setPadding(dp(20),dp(28),dp(20),dp(28)); page.setBackgroundColor(0xff0c0e16);
        scroll.addView(page);
        page.addView(label("BLACKBOX NEXT",27,0xfff4f6ff));
        TextView sub=label("DUAL VIRTUALIZATION • APP LIBRARY + VM COMPANION",11,0xff9da8c0);
        page.addView(sub);
        LinearLayout hero=new LinearLayout(this); hero.setOrientation(1); hero.setPadding(dp(16),dp(18),dp(16),dp(18));
        hero.setBackgroundColor(0xff191d2b);
        LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,-2); hp.topMargin=dp(22); page.addView(hero,hp);
        hero.addView(label("Your app workspace",20,0xfff4f6ff));
        TextView desc=label("Import APK files into private storage, inspect package metadata, and hand off installation to Android.",14,0xffa0a9be);
        hero.addView(desc);
        Button add=btn("＋  Import APK"); hero.addView(add);
        add.setOnClickListener(v->{ Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT); i.addCategory(Intent.CATEGORY_OPENABLE); i.setType("*/*"); i.putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"application/vnd.android.package-archive","application/octet-stream"}); startActivityForResult(i,PICK_APK); });
        status=label("",13,0xffa0a9be); LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,-2); sp.topMargin=dp(16); page.addView(status,sp);
        page.addView(label("IMPORTED APPLICATIONS",13,0xfff4f6ff));
        list=new LinearLayout(this); list.setOrientation(1); page.addView(list);
        LinearLayout vm=new LinearLayout(this); vm.setOrientation(1); vm.setPadding(dp(16),dp(16),dp(16),dp(16)); vm.setBackgroundColor(0xff191d2b);
        LinearLayout.LayoutParams vp=new LinearLayout.LayoutParams(-1,-2); vp.topMargin=dp(24); page.addView(vm,vp);
        vm.addView(label("Virtual machine companion",18,0xfff4f6ff));
        vm.addView(label("Use the included PC PowerShell helper to create an Android-x86 virtual machine in Oracle VirtualBox. The VM runs separately on your computer.",13,0xffa0a9be));
        Button guide=btn("View VM setup instructions"); vm.addView(guide);
        guide.setOnClickListener(v->new android.app.AlertDialog.Builder(this).setTitle("VirtualBox setup")
            .setMessage("On your PC: install Oracle VirtualBox, download a compatible Android-x86 ISO from its official project, then run vm-companion/create-android-vm.ps1 -IsoPath <ISO path>. Start the VM and install Android-x86. This is a separate guest OS, not an in-phone app clone.")
            .setPositiveButton("OK",null).show());
        LinearLayout.LayoutParams noteLp=new LinearLayout.LayoutParams(-1,-2); noteLp.topMargin=dp(22);
        TextView note=label("Prototype limitation: APKs are stored privately. Android's standard sandbox does not allow arbitrary APKs to execute as isolated clones inside this host. Full BlackBox framework virtualization is a separate engine-development phase.",12,0xffa0a9be);
        page.addView(note,noteLp);
        setContentView(scroll);
    }

    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data) {
        super.onActivityResult(requestCode,resultCode,data);
        if(requestCode==PICK_APK && resultCode==RESULT_OK && data!=null && data.getData()!=null) importApk(data.getData());
    }

    private void importApk(Uri uri) {
        File dest=null;
        try {
            File dir=new File(getFilesDir(),"imported-apks"); if(!dir.exists()) dir.mkdirs();
            dest=new File(dir,"apk-"+System.currentTimeMillis()+".apk");
            try(InputStream in=getContentResolver().openInputStream(uri); FileOutputStream out=new FileOutputStream(dest)) {
                if(in==null) throw new IOException("Unable to read selected file");
                byte[] buf=new byte[8192]; int n; while((n=in.read(buf))!=-1) out.write(buf,0,n);
            }
            PackageInfo pi=getPackageManager().getPackageArchiveInfo(dest.getAbsolutePath(),0);
            if(pi==null) { dest.delete(); toast("Selected file is not a valid APK."); return; }
            refresh(); toast("APK saved to private library.");
        } catch(Exception e) { if(dest!=null) dest.delete(); toast("Import failed: "+e.getMessage()); }
    }

    private void refresh() {
        if(list==null) return;
        list.removeAllViews();
        File dir=new File(getFilesDir(),"imported-apks");
        File[] apks=dir.listFiles((d,n)->n.toLowerCase().endsWith(".apk"));
        status.setText((apks==null?0:apks.length)+" APK file(s) in private library");
        if(apks==null || apks.length==0) { list.addView(label("No APKs yet. Tap Import APK to add one.",14,0xffa0a9be)); return; }
        for(File apk:apks) addCard(apk);
    }

    private void addCard(File apk) {
        PackageInfo pi=getPackageManager().getPackageArchiveInfo(apk.getAbsolutePath(),0);
        String pkg=pi==null?"Unknown package":pi.packageName;
        String name=apk.getName();
        if(pi!=null && pi.applicationInfo!=null) { pi.applicationInfo.sourceDir=apk.getAbsolutePath(); pi.applicationInfo.publicSourceDir=apk.getAbsolutePath(); CharSequence l=pi.applicationInfo.loadLabel(getPackageManager()); if(l!=null) name=l.toString(); }
        LinearLayout card=new LinearLayout(this); card.setOrientation(1); card.setPadding(dp(14),dp(14),dp(14),dp(14)); card.setBackgroundColor(0xff191d2b);
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2); cp.topMargin=dp(8); list.addView(card,cp);
        card.addView(label(name,17,0xfff4f6ff)); card.addView(label(pkg,12,0xffa0a9be));
        LinearLayout row=new LinearLayout(this); card.addView(row);
        Button install=btn("Install"); row.addView(install,new LinearLayout.LayoutParams(0,-2,1));
        install.setOnClickListener(v->installApk(apk));
        Button launch=btn("Open"); row.addView(launch,new LinearLayout.LayoutParams(0,-2,1));
        launch.setOnClickListener(v->{ Intent i=getPackageManager().getLaunchIntentForPackage(pkg); if(i==null) toast("Install this APK first."); else startActivity(i); });
        Button remove=btn("Remove"); row.addView(remove,new LinearLayout.LayoutParams(0,-2,1));
        remove.setOnClickListener(v->{ if(apk.delete()) refresh(); else toast("Could not remove APK."); });
    }

    private void installApk(File apk) {
        try {
            Uri u=FileProvider.getUriForFile(this,getPackageName()+".files",apk);
            Intent i=new Intent(Intent.ACTION_VIEW); i.setDataAndType(u,"application/vnd.android.package-archive");
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION); startActivity(i);
        } catch(Exception e) { toast("Installer handoff failed: "+e.getMessage()); }
    }
    private void toast(String s) { Toast.makeText(this,s,Toast.LENGTH_LONG).show(); }
}
