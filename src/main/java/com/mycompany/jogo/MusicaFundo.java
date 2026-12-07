package com.mycompany.jogo;

import java.io.BufferedInputStream;
import java.io.InputStream;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.SourceDataLine;

public class MusicaFundo {

    private static volatile boolean tocando = false;
    private static volatile boolean mutado = false;
    private static Thread threadMusica;
    private static SourceDataLine linhaAudio;

    public static void iniciar(String caminhoArquivo) {
        if (tocando) return;
        tocando = true;

        threadMusica = new Thread(() -> {
            while (tocando) {
                try (InputStream is = MusicaFundo.class.getResourceAsStream(caminhoArquivo)) {
                    if (is == null) {
                        System.err.println("Aviso: Arquivo de música não encontrado: " + caminhoArquivo);
                        tocando = false;
                        return;
                    }

                    AudioInputStream in = AudioSystem.getAudioInputStream(new BufferedInputStream(is));
                    AudioFormat baseFormat = in.getFormat();
                    AudioFormat decodedFormat = new AudioFormat(
                        AudioFormat.Encoding.PCM_SIGNED,
                        baseFormat.getSampleRate(),
                        16,
                        baseFormat.getChannels(),
                        baseFormat.getChannels() * 2,
                        baseFormat.getSampleRate(),
                        false
                    );

                    try (AudioInputStream din = AudioSystem.getAudioInputStream(decodedFormat, in)) {
                        DataLine.Info info = new DataLine.Info(SourceDataLine.class, decodedFormat);
                        linhaAudio = (SourceDataLine) AudioSystem.getLine(info);
                        linhaAudio.open(decodedFormat);
                        linhaAudio.start();

                        byte[] buffer = new byte[4096];
                        int bytesLidos;
                        while (tocando && (bytesLidos = din.read(buffer, 0, buffer.length)) != -1) {
                            if (!mutado) {
                                linhaAudio.write(buffer, 0, bytesLidos);
                            } else {
                                Thread.sleep(50);
                            }
                        }

                        linhaAudio.drain();
                        linhaAudio.stop();
                        linhaAudio.close();
                    }
                } catch (Exception e) {
                    System.err.println("Erro ao tocar música: " + e.getMessage());
                    tocando = false;
                }
            }
        });

        threadMusica.setDaemon(true);
        threadMusica.start();
    }

    public static void parar() {
        tocando = false;
        if (linhaAudio != null && linhaAudio.isOpen()) {
            linhaAudio.stop();
            linhaAudio.close();
        }
    }

    public static void alternarMudo() {
        mutado = !mutado;
    }

    public static void definirVolume(float decibeis) {
        if (linhaAudio != null && linhaAudio.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl gainControl = (FloatControl) linhaAudio.getControl(FloatControl.Type.MASTER_GAIN);
            gainControl.setValue(decibeis);
        }
    }
}