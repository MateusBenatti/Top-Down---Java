package com.benatti.main;

import java.io.*;
import javax.sound.sampled.*;

public class Sound {
	//VERSÃO MAIS AVANÇADA
	public static class Clips{//Uma classe dentro de outra
		public Clip[] clips;
		private int p, count;
		
		public Clips(byte[] buffer, int count) throws LineUnavailableException, IOException, UnsupportedAudioFileException {
			if(buffer == null) 
				return;
			
			clips = new Clip[count];
			this.count = count;
			
			for(int i = 0; i < count; i++) {
				clips[i] = AudioSystem.getClip();
				clips[i].open(AudioSystem.getAudioInputStream(new ByteArrayInputStream(buffer)));
				
			}
		}
		
		public void play() {//Para tocar a musica 1 vez so
			if(clips == null)return;
			clips[p].stop();
			clips[p].setFramePosition(0);//pq quero q começa do 0
			clips[p].start();
			p++;
			if(p>=count)
				p=0;
		}
		
		public void loop() {//Rodar infinito
			if(clips == null)return;
			clips[p].loop(300);
			
		}
	}
	
	public static Clips music = load("/music.wav",1);
	public static Clips hurt = load("/hurt.wav",1);
	
	private static Clips load(String name, int count) {
		try {
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			DataInputStream dis = new DataInputStream(Sound.class.getResourceAsStream(name));//Pega o arquivo
			
			byte[] buffer = new byte[1024];
			int read = 0;
			while((read = dis.read(buffer)) >= 0) {
				baos.write(buffer, 0, read);
			}
			dis.close();
			byte[] data = baos.toByteArray();
			return new Clips(data, count);
		}catch(Exception e) {
			try {
				return new Clips(null, 0);
			} catch (Exception ee) {
				return null;
			}
		}
	}

	//VERSÃO MAIS SIMPLES DE AUDIO
	/*private AudioClip clip;
	
	public static final Sound musicBackground = new Sound("/music.wav");
	public static final Sound hurtEffect = new Sound("/hurt.wav");
	
	private Sound (String name) {
		try {
			clip = Applet.newAudioClip(Sound.class.getResource(name));
		}catch(Throwable e) {}
	}
	
	public void play() {
		try {
			new Thread() {
				public void run() {
					clip.play();
				}
			}.start();
		}catch(Throwable e) {}
	}
	public void loop() {
		try {
			new Thread() {
				public void run() {
					clip.loop();
				}
			}.start();
		}catch(Throwable e) {}
	}*/
}
