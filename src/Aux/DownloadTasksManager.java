package Aux;

import Messages.FileBlockAnswerMessage;
import Messages.FileBlockRequestMessage;
import Messages.FileSearchResult;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.security.NoSuchAlgorithmException;

public class DownloadTasksManager {
	
	private class Requester extends Thread{
		
		Socket socket;
		private ObjectInputStream in;
		private ObjectOutputStream out;
		private FileBlockRequestMessage[] requests;
		private FileBlockAnswerMessage[] answers;
		
		public Requester(Socket socket, FileBlockRequestMessage[] requests) {
			this.socket = socket;
			try {
				in = new ObjectInputStream(socket.getInputStream());
				out = new ObjectOutputStream(socket.getOutputStream());				
			} catch (IOException e) {
				e.printStackTrace();
			}
			this.requests = requests;
			answers = new FileBlockAnswerMessage[requests.length]; 
		}
		
		public FileBlockAnswerMessage[] getAnswers() {
			return answers;
		}
		
		@Override
		public void run() {
			FileBlockAnswerMessage temp;
			for(int i = 0; i != requests.length; i++) {
				try {
					out.writeObject(requests[i]);
					while(true) {
						temp = (FileBlockAnswerMessage) in.readObject();
						if(temp != null) {
							answers[i] = temp;
							break;
						}					
					}
				} catch (IOException | ClassNotFoundException e) {
//					exceção
				}
			}
		}
		
	}
	
	private FileBlockRequestMessage[] requests;
	private Socket[] sockets;
	private final int LENGTH = 10240;

	private void DownloadTaskManager(FileSearchResult[] results) throws NoSuchAlgorithmException {
		FileSearchResult result = results[0];
		int size = result.getSize();
		int offset = 0;
		int i = 0;
		requests = new FileBlockRequestMessage[Math.ceilDiv(size, LENGTH)];
		while (offset < size && i != requests.length) {
			int add = Math.min(LENGTH, size - offset);
			requests[i] = new FileBlockRequestMessage(offset, add, result.getHash());
			offset += add;
		}
		sockets = new Socket[results.length];
		for(int j = 0; j != results.length; j++) {
			try {
				sockets[i] = new Socket(results[j].getIp(), results[j].getPort());
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}
	
	private FileBlockRequestMessage[][] divideRequests(){
		FileBlockRequestMessage[][] res = new FileBlockRequestMessage[sockets.length][];
		int temp = Math.ceilDiv(requests.length, res.length);
		int j = 0;
		for(int i = 0; i != res.length; i++) {
			int k = 0;
			res[i] = new FileBlockRequestMessage[Math.min(temp, requests.length - (i * temp))];
			while(j%temp != 0 && k != res[i].length) {
				res[i][k] = requests[j];
				j++;
				k++;
			}			
		}
		return null;
	}
}
