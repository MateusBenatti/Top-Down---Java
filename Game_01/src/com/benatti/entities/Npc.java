package com.benatti.entities;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

import com.benatti.main.Game;

public class Npc extends Entities{
	
	public String[] frases = new String[3];
	public boolean showMessage = false, show = false;
	public int curIndexMsg = 0;
	public int fraseIndex = 0;
	
	public int time = 0, maxTime = 5;

	public Npc(int x, int y, int width, int height, BufferedImage sprite) {
		super(x, y, width, height, sprite);
		frases[0] = "Olá! Seja bem vindo ao jogo Teste";
		frases[1] = "Destrua todos os inimigos";
		frases[2] = "Precione Enter para o Jogo Iniciar";
	}
	
	public void tick() {
		int xPlayer = Game.player.getX();
		int yPlayer = Game.player.getY();
		
		int xNpc = (int)x;
		int yNpc = (int)y;
		
		//Distancia do npc para comecar a aparecer a mensagem
		if(Math.abs(xPlayer-xNpc)<10 && Math.abs(yPlayer-yNpc)<10) {
			if(show == false) {
				showMessage = true;
				show = true;
			}
		}else {
			//showMessage = false;
		}
		
		//Animação da fala
		if(showMessage) {
			time++;
			if(time >= maxTime) {
				time = 0;
				if(curIndexMsg< frases[fraseIndex].length()) {
					curIndexMsg++;
				}else {
					if(fraseIndex < frases.length-1) {
						fraseIndex++;
						curIndexMsg = 0;
					}
				}
			}
		}
	}
	
	public void render(Graphics g) {
		super.render(g);
		if(showMessage) {
			/*g.setColor(Color.white);
			g.fillRect(9, 9, Game.WIDTH-18, Game.HEIGHT-18);
			g.setColor(Color.blue);
			g.fillRect(10, 10, Game.WIDTH-20, Game.HEIGHT-20);*/
			g.drawImage(Game.spritesheet.getSprite(0, 120, 150, 40), (int)Game.npc.x-15, (int)Game.npc.y-40, null);
			
			g.setColor(Color.black);
			g.setFont(Game.font4);
			//g.drawString(frases[0], (int)x-40, (int)y);
			g.drawString(frases[fraseIndex].substring(0, curIndexMsg), (int)x-11, (int)y-20);
			//g.drawString(">Precione Enter<", (int)x+21, (int)y-10);
		}
	}

}
