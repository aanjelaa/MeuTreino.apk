package br.com.meutreino;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import java.security.MessageDigest;

/** Deixa a "Minha Agenda Leve" (e só ela) ler o plano da semana e os dias treinados. Não permite alterar nada. */
public class AgendaProvider extends ContentProvider {
    static final String AGENDA = "br.com.minhaagendaleve";
    /** Impressão digital da chave que assina a Minha Agenda Leve. */
    static final String CHAVE = "579043c658f6b6441702ebeeb961637335213edbe21b6c069b8bd5b3fd35f6a7";

    static void publicar(Context c, String json) {
        c.getSharedPreferences("agenda", Context.MODE_PRIVATE).edit().putString("json", json).apply();
    }

    private boolean permitido() {
        try {
            if (!AGENDA.equals(getCallingPackage())) return false;
            PackageManager pm = getContext().getPackageManager();
            Signature[] s;
            if (Build.VERSION.SDK_INT >= 28) {
                PackageInfo i = pm.getPackageInfo(AGENDA, PackageManager.GET_SIGNING_CERTIFICATES);
                s = i.signingInfo.getApkContentsSigners();
            } else {
                s = pm.getPackageInfo(AGENDA, PackageManager.GET_SIGNATURES).signatures;
            }
            if (s == null || s.length != 1) return false;
            StringBuilder h = new StringBuilder();
            for (byte b : MessageDigest.getInstance("SHA-256").digest(s[0].toByteArray())) h.append(String.format("%02x", b));
            return CHAVE.contentEquals(h);
        } catch (Exception e) { return false; }
    }

    @Override public Bundle call(String metodo, String arg, Bundle extras) {
        if (!"ler".equals(metodo) || !permitido()) throw new SecurityException("sem acesso");
        Bundle b = new Bundle();
        b.putString("json", getContext().getSharedPreferences("agenda", Context.MODE_PRIVATE).getString("json", ""));
        return b;
    }

    @Override public boolean onCreate() { return true; }
    @Override public Cursor query(Uri u, String[] p, String s, String[] a, String o) { return null; }
    @Override public String getType(Uri u) { return null; }
    @Override public Uri insert(Uri u, ContentValues v) { return null; }
    @Override public int delete(Uri u, String s, String[] a) { return 0; }
    @Override public int update(Uri u, ContentValues v, String s, String[] a) { return 0; }
}
