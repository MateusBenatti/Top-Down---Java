package com.benatti.main;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import com.benatti.world.Camera;
import com.benatti.world.World;

public class Menu {

	public String[] option = {"novo jogo", "carregar jogo","sair"}; 
	
	public int currentOption = 0;
	public int maxOption = option.length -1;
	
	public boolean up, down, enter;
	
	public static boolean pause = false;
	
	public static boolean saveExists = false;
	public static boolean saveGame = false;
	
	
	public void tick() {
		File file = new File("save.txt");
		if(file.exists()) {
			saveExists = true;
		}else {
			saveExists = false;
		}
		if(up){
			up = false;
			currentOption--;
			if(currentOption<0) {
				currentOption = maxOption;
			}
		}
		if(down) {
			down = false;
			currentOption++;
			if(currentOption>maxOption) {
				currentOption = 0;
			}
		}
		if(enter) {
			//Sound.music.play();
			enter = false;
			if(option[currentOption] == "novo jogo" || option[currentOption] == "continuar") {
				Game.gameState = "Normal";
				pause = false;
				file = new File("save.txt");
				file.delete();
			}else if(option[currentOption] == "carregar jogo") {
				file = new File("save.txt");
				if(file.exists()) {
					String saver = loadGame(10);
					apllySave(saver);
				}
			}else if(option[currentOption] == "sair"){
				System.exit(1);
			}
		}	
	}
	
	public static void apllySave(String str) {
		String[] spl = str.split("/");
		for(int i = 0; i < spl.length;i++) {
			String[] spl2 = spl[i].split(":");
			switch(spl2[0]) {
				case "level":
					World.restarGame("level"+spl2[1]+".png");
					Game.gameState = "Normal";
					pause = false;
					break;
				case "vida":
					Game.player.life = Integer.parseInt(spl2[1]);
					break;
			}
		}
	}
	
	public static String loadGame(int encode) {
		String line = "";
		File file = new File("save.txt");
		if(file.exists()) {
			try {
				String singleline = null;
				BufferedReader reader = new BufferedReader(new FileReader("save.txt"));
				try {
					while((singleline = reader.readLine()) != null) {
						String[] transition = singleline.split(":"); 
						char[] val = transition[1].toCharArray();
						transition[1] = "";
						for(int i = 0; i < val.length;i++) {
							val[i] -= encode;
							transition[1]+=val[i];
						}
						line+=transition[0];
						line+=":";
						line+=transition[1];
						line+="/";
					}
				}catch(IOException e) {}
			}catch(FileNotFoundException e){}
		}
		
		return line;
	}
	
	public static void saveGame(String[] val1, int[] val2, int encode) {
		BufferedWriter write = null;
		try {
			write = new BufferedWriter(new FileWriter("save.txt"));//Nome do arquivo q vai salvar
		}catch(IOException e) {
			e.printStackTrace();
		}
		
		for(int i = 0;i < val1.length;i++) {
			String current = val1[i];
			current += ":";
			char[] value = Integer.toString(val2[i]).toCharArray();
			for(int n = 0;n < value.length;n++) {
				value[n] += encode;
				current+=value[n];
			}
			try{
				write.write(current);
				if(i < val1.length - 1) {
					write.newLine();
				}
			}catch(IOException e) {}
		}
		try {
			write.flush();
			write.close();
		}catch(IOException e) {}
	}
	
	public void render(Graphics g) {
		/*g.setColor(Color.black);*///Imagem de Fundo, imagem de fundo
		//Deixar o fundo escuro mas transparente
		Graphics2D g2 = (Graphics2D)g;
		g2.setColor(new Color(0,0,0,150));
		g2.fillRect(0, 0, Game.WIDTH*Game.SCALE, Game.HEIGHT*Game.SCALE);
		g.setColor(Color.red);//Texto do Menu
		//g.setFont(new Font("arial",Font.BOLD,45));
		g.setFont(Game.font3);
		g.drawString(">Danki.Code<", (Game.WIDTH*Game.SCALE)/2 - 210, (Game.HEIGHT*Game.SCALE)/2 - 150);
		
		//Opções dp Menu
		g.setColor(Color.white);
		//g.setFont(new Font("arial",Font.BOLD,26));
		g.setFont(Game.font1);
		if(pause == false)
			g.drawString("Novo Jogo", (Game.WIDTH*Game.SCALE)/2 - 50, 165);
		else
			g.drawString("Continuar", (Game.WIDTH*Game.SCALE)/2 - 45, 165);
		g.drawString("Carregar Jogo", (Game.WIDTH*Game.SCALE)/2 - 70, 215);
		g.drawString("Sair", (Game.WIDTH*Game.SCALE)/2 -10, 265);
		
		if(option[currentOption] == "novo jogo") {
			if(pause == false)
				g.drawString(">", (Game.WIDTH*Game.SCALE)/2 - 80, 165);
			else
				g.drawString(">", (Game.WIDTH*Game.SCALE)/2 - 75, 165);
		}else if (option[currentOption] == "carregar jogo") {
			g.drawString(">", (Game.WIDTH*Game.SCALE)/2 - 100, 215);
		}else if (option[currentOption] == "sair") {
			g.drawString(">", (Game.WIDTH*Game.SCALE)/2 - 40, 265);
		}
		
	}
}
