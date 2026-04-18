package com.benatti.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class AStar {//Listar todos os objetos para saberem onde estao
	//Vai ser utilizado para fazer a IA dos mobs

	public static double lastTime = System.currentTimeMillis();
	private static Comparator<Node> nodeSorter = new Comparator<Node>() {
		public int compare(Node n0, Node n1) {
			if(n1.fCost < n0.fCost) 
				return +1;
			if(n1.fCost > n0.fCost) 
				return -1;
			
			return 0;
			
		}
	}; 
	
	public static boolean clear() {
		if(System.currentTimeMillis() - lastTime >= 100) {
			return true;
		}
		return false;
	}
	
	public static List<Node> findPath/*acharCaminho*/(World world, Vector2i start, Vector2i end){
		lastTime = System.currentTimeMillis();
		//O inimigo vai ter 2 listas para percorrer, a openList (Possiveis posiçoes q ele tem q percorer para achar o player)
		//E a closedList(posiçoes q ja verifiquei e q nao sao validas para verificar)
		List<Node> openList = new ArrayList<Node>();
		List<Node> closedList = new ArrayList<Node>();
		
		Node current = new Node(start, null,0, getDistance(start, end)); /*Posição atual*/
		
		openList.add(current);
		while(openList.size() > 0) {
			Collections.sort(openList, nodeSorter);
			current = openList.get(0);
			if(current.tile.equals(end)) {
				//Chegamos no ponto final, basta retornar o valor
				List<Node> path = new ArrayList<Node>();
				while(current.parent != null) {
					path.add(current);
					current = current.parent;
				}
				//Otimização, ja nao precisamos mais das listas
				openList.clear();
				closedList.clear();
				return path;
			}
			
			openList.remove(current);
			closedList.add(current);
			
			//pegar todas as posiçoes visinhas do inimigo e ver se pode ir nelas
			for(int i = 0;i < 9; i ++) {
				if (i == 4 ) //essa é a posição do inimigo, nao tem pq verificar a posição q ele ja esta
					continue;
				//Forma de trabalhar com vetor de 1 dimenção com x e y
				int x = current.tile.x, y = current.tile.y;
				int xi = (i%3)-1, yi = (i/3)-1;
				Tile tile = World.tiles[x+xi+((y+yi)*World.WIDTH)];
				if(tile == null)
					continue;
				if(tile instanceof WallTile)
					continue;
				if(i == 0) {
					//Essas duas linhas de codigo servem para o inimigo conseguir andar na diagonal sem dar conflito com as paredes e como esse algoritio so funcionaria para andar para os lados precisa disso para andar na diagonal
					Tile test = World.tiles[x+xi+1+((y+yi)*World.WIDTH)];
					Tile test2 = World.tiles[x+xi+((y+yi+1)*World.WIDTH)];
					if(test instanceof WallTile || test2 instanceof WallTile) {
						continue;
					}
				}else if (i == 2) {
					Tile test = World.tiles[x+xi-1+((y+yi)*World.WIDTH)];
					Tile test2 = World.tiles[x+xi+((y+yi+1)*World.WIDTH)];
					if(test instanceof WallTile || test2 instanceof WallTile) {
						continue;
					}
				}else if (i == 6) {
					Tile test = World.tiles[x+xi+((y+yi-1)*World.WIDTH)];
					Tile test2 = World.tiles[x+xi+1+((y+yi)*World.WIDTH)];
					if(test instanceof WallTile || test2 instanceof WallTile) {
						continue;
					}
				}else if (i == 8) {
					Tile test = World.tiles[x+xi+((y+yi-1)*World.WIDTH)];
					Tile test2 = World.tiles[x+xi-1+((y+yi)*World.WIDTH)];
					if(test instanceof WallTile || test2 instanceof WallTile) {
						continue;
					}
				}
				//Vai sempre pegar o caminho mais curto
				Vector2i a = new Vector2i(x+xi, y+yi);
				double gCost = current.gCost + getDistance(current.tile,a);
				double hCost = getDistance(a,end);
				
				Node node = new Node(a, current, gCost, hCost);
				if(vecInList(closedList, a) && gCost >= current.gCost)//Verificar se o novo Node q criou em cima esta na closed list pra nao ter q adicionar de novo
					continue;
				if(!vecInList(openList, a)) {//Se nao estiver na lista adiciona
					openList.add(node);
				}else if(gCost < current.gCost) {//Caso esteja na minha lista mas a posição agr é menor do q a q esta la, remove a q esta la e adiciona a com o menor valor
					openList.remove(current);
					openList.add(node);
					//ter o caminho mais curto
				}
			}
		}
		closedList.clear();
		return null;
	}
	
	private static boolean vecInList(List<Node>	list, Vector2i vector) {//Verifica se a posição q ta verificando ja existe na lista
		for(int i = 0; i < list.size();i++) {
			if (list.get(i).tile.equals(vector)) {
				return true;
			}
		}
		return false;
	}
	
	private static double getDistance(Vector2i tile, Vector2i goal) {
		double dx = tile.x - goal.x;
		double dy = tile.y - goal.y;
		
		return Math.sqrt(dx*dx + dy*dy);
	}
}
