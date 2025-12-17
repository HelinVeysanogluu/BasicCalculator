package com.helinveysanoglu.basithesapmakinesi

import android.app.Activity
import android.widget.Button
import android.widget.EditText
import kotlin.math.abs
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

class HesapMakinesi(private val activity: Activity) {

    private val ekran: EditText by lazy { activity.findViewById(R.id.sonucekrani) }
    private var girilenIfade: String = ""
    private var mevcutSayiMetni: String = ""
    private var ilkSayi: Double? = null
    private var bekleyenIslem: Islem? = null
    private var yeniGirisMi: Boolean = false

    private val df = DecimalFormat("#.##########", DecimalFormatSymbols(Locale.US))

    private enum class Islem { TOPLA, CIKAR, CARP, BOL }

    fun olustur(): HesapMakinesi {
        baglaRakamTuslari()
        baglaDigerTuslar()
        guncelleEkran()
        return this
    }

    private fun baglaRakamTuslari() {
        val rakamIdleri = listOf(
            R.id.sifir, R.id.bir, R.id.iki, R.id.uc, R.id.dort,
            R.id.bes, R.id.alti, R.id.yedi, R.id.sekiz, R.id.dokuz
        )

        rakamIdleri.forEach { id ->
            activity.findViewById<Button>(id).setOnClickListener { btn ->
                val tus = (btn as Button).text.toString()
                rakamBas(tus)
            }
        }
        activity.findViewById<Button>(R.id.nokta).setOnClickListener { noktaBas() }
    }

    private fun baglaDigerTuslar() {
        activity.findViewById<Button>(R.id.c).setOnClickListener { temizle() }
        activity.findViewById<Button>(R.id.bol).setOnClickListener { operatorSec(Islem.BOL) }
        activity.findViewById<Button>(R.id.carp).setOnClickListener { operatorSec(Islem.CARP) }
        activity.findViewById<Button>(R.id.eksi).setOnClickListener { operatorSec(Islem.CIKAR) }
        activity.findViewById<Button>(R.id.arti).setOnClickListener { operatorSec(Islem.TOPLA) }
        activity.findViewById<Button>(R.id.esit).setOnClickListener { esittirBas() }
    }

    private fun guncelleEkran() {
        if (girilenIfade.isEmpty()) {
            ekran.setText("0")
        } else {
            ekran.setText(girilenIfade)
        }
        ekran.setSelection(ekran.text.length)
    }

    private fun formatla(x: Double): String {
        val sifirla = df.format(x)
        return if (sifirla.contains('.')) sifirla.trimEnd('0').trimEnd('.') else sifirla
    }

    private fun mevcutSayiyiAl(): Double =
        mevcutSayiMetni.toDoubleOrNull() ?: 0.0

    private fun rakamBas(sayi: String) {
        if (yeniGirisMi) {
            temizle()
        }
        mevcutSayiMetni += sayi
        girilenIfade += sayi
        guncelleEkran()
    }

    private fun noktaBas() {
        if (yeniGirisMi) {
            temizle()
        }

        if (!mevcutSayiMetni.contains(".")) {
            if (mevcutSayiMetni.isEmpty()) {
                mevcutSayiMetni = "0."
                girilenIfade += "0."
            } else {
                mevcutSayiMetni += "."
                girilenIfade += "."
            }
            guncelleEkran()
        }
    }

    private fun temizle() {
        ilkSayi = null
        bekleyenIslem = null
        girilenIfade = ""
        mevcutSayiMetni = ""
        yeniGirisMi = false
        guncelleEkran()
    }

    private fun operatorSec(op: Islem) {
        if (girilenIfade.isEmpty() && ilkSayi == null && op == Islem.CIKAR) {
            girilenIfade = "-"
            mevcutSayiMetni = "-"
            guncelleEkran()
            return
        }

        val suAnki = mevcutSayiyiAl()

        if (mevcutSayiMetni.isEmpty() && ilkSayi != null) {
            girilenIfade = girilenIfade.dropLast(1) + opSembol(op)
            bekleyenIslem = op
            guncelleEkran()
            return
        }

        if (ilkSayi == null) {
            ilkSayi = suAnki
        } else if (!yeniGirisMi) {
            ilkSayi = uygula(ilkSayi!!, suAnki, bekleyenIslem) ?: run {
                hataGoster(); return
            }
            girilenIfade = formatla(ilkSayi!!)
        }

        bekleyenIslem = op
        girilenIfade += opSembol(op)
        mevcutSayiMetni = ""
        yeniGirisMi = false
        guncelleEkran()
    }

    private fun esittirBas() {
        val ilk = ilkSayi
        val islemBekleyen = bekleyenIslem
        if (ilk == null || islemBekleyen == null || mevcutSayiMetni.isEmpty()) {
            return
        }

        val mevcut = mevcutSayiyiAl()
        val sonuc = uygula(ilk, mevcut, islemBekleyen) ?: run {
            hataGoster(); return
        }

        val sonucStr = formatla(sonuc)
        girilenIfade = "= $sonucStr"
        mevcutSayiMetni = sonucStr
        ilkSayi = null
        bekleyenIslem = null
        yeniGirisMi = true
        guncelleEkran()
    }

    private fun uygula(a: Double, b: Double, op: Islem?): Double? {
        return when (op) {
            Islem.TOPLA -> a + b
            Islem.CIKAR -> a - b
            Islem.CARP -> a * b
            Islem.BOL -> if (abs(b) < 1e-12) null else a / b
            null -> b
        }
    }

    private fun opSembol(op: Islem): String = when (op) {
        Islem.TOPLA -> "+"
        Islem.CIKAR -> "-"
        Islem.CARP -> "×"
        Islem.BOL -> "/"
    }

    private fun hataGoster(): Nothing? {
        girilenIfade = "Hatalı İşlem"
        mevcutSayiMetni = ""
        ilkSayi = null
        bekleyenIslem = null
        yeniGirisMi = true
        guncelleEkran()
        return null
    }
}