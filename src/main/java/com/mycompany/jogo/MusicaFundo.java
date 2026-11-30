package com.mycompany.jogo;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import java.io.BufferedInputStream;
import java.io.InputStream;

public class MusicaFundo {

    private static Clip clip;
    private static boolean mutado = false;

    public static void iniciar(String caminhoArquivo) {
        try {
            if (clip != null && clip.isRunning()) {
                return;
            }

            InputStream is = MusicaFundo.class.getResourceAsStream(caminhoArquivo);
            if (is == null) {
                System.err.println("Aviso: Arquivo de música não encontrado: " + caminhoArquivo);
                return;
            }

            AudioInputStream audioStream = AudioSystem.getAudioInputStream(new BufferedInputStream(is));
            clip = AudioSystem.getClip();
            clip.open(audioStream);

            definirVolume(-10.0f);

            clip.loop(Clip.LOOP_CONTINUOUSLY);
            clip.start();

        } catch (Exception e) {
            System.err.println("Erro ao tocar música: " + e.getMessage());
        }
    }

    public static void parar() {
        if (clip != null && clip.isRunning()) {
            clip.stop();
        }
    }

    public static void alternarMudo() {
        if (clip == null) return;

        if (mutado) {
            clip.loop(Clip.LOOP_CONTINUOUSLY);
            clip.start();
            mutado = false;
        } else {
            clip.stop();
            mutado = true;
        }
    }

    public static void definirVolume(float decibeis) {
        if (clip != null && clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            gainControl.setValue(decibeis);
        }
    }
}