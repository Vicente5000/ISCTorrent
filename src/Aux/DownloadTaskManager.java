package Aux;

import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;

import Messages.FileBlockAnswerMessage;
import Messages.FileBlockRequestMessage;
import Messages.FileSearchResult;

public class DownloadTaskManager extends Thread{

	private class Requester extends Thread {

		Socket socket;
		private ObjectInputStream in;
		private ObjectOutputStream out;
		private DownloadTaskManager father;
		private int count;

		public int getCount() {
			return count;
		}

		public Requester(InetAddress address, int port, DownloadTaskManager father) {
			this.father = father;
			try {
				this.socket = new Socket(address, port);
				out = new ObjectOutputStream(socket.getOutputStream());
				System.out.println("out");
			} catch (IOException e) {
				e.printStackTrace();
			}
			answers = new ArrayList<FileBlockAnswerMessage>();
		}

		public Socket getSocket() {
			return socket;
		}

		@Override
		public void run() {
			Object temp;
			count = 0;
			try {
				in = new ObjectInputStream(socket.getInputStream());
				System.out.println("in");
				FileBlockRequestMessage send = father.getBlock();
				while (send != null) {
					out.writeObject(send);
					temp = in.readObject();
					father.addAnswerBlock((FileBlockAnswerMessage) temp);
					count ++;
					send = father.getBlock();
				}
			} catch (IOException | ClassNotFoundException e) {
				e.printStackTrace();
			}
		}
	}

	private String timeString;
	private ArrayList<FileBlockRequestMessage> requests;
	private ArrayList<FileBlockAnswerMessage> answers;
	private InetAddress[] addresses;
	private int[] ports;
	private final int LENGTH = 10240;

	public DownloadTaskManager(FileSearchResult[] results) throws NoSuchAlgorithmException {
		FileSearchResult result = results[0];
		int size = result.getSize();
		int offset = 0;
		requests = new ArrayList<FileBlockRequestMessage>();
		while (offset < size) {
			int add = Math.min(LENGTH, size - offset);
			requests.add(new FileBlockRequestMessage(offset, add, result.getHash()));
			offset += add;
		}
		addresses = new InetAddress[results.length];
		ports = new int[results.length];
		for (int j = 0; j != results.length; j++) {
			addresses[j] = results[j].getAddress();
			ports[j] = results[j].getPort();
		}
	}

	public String getTimeString() {
		return timeString;
	}

	public synchronized FileBlockRequestMessage getBlock() {
		if (requests.isEmpty())
			return null;
		return requests.removeFirst();
	}
	
	public void addAnswerBlock(FileBlockAnswerMessage fbam) {
		answers.add(fbam);
	}

	public FileBlockAnswerMessage[] getAnswers() {
		return answers.toArray(new FileBlockAnswerMessage[0]);
	}
	
	@Override
	public void run() {
		Thread[] requesters = new Requester[addresses.length];
		int[] counts = new int[requesters.length];
		for (int i = 0; i != addresses.length; i++) {
			requesters[i] = new Requester(addresses[i], ports[i], this);
		}
		
		long start = System.currentTimeMillis();
		
		for (Thread e : requesters) {
			e.start();
		}
		
		for (int i = 0; i != requesters.length; i++) {
			try {
				requesters[i].join();
				counts[i] = ((DownloadTaskManager.Requester) requesters[i]).getCount();
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}
		
		long end = System.currentTimeMillis();
		
		int time = (int)((end - start)/1000);
		
		timeString = "Descarga completa. \n";
		for(int i = 0; i != requesters.length; i++) {
			timeString += "Fornecedor " + ((DownloadTaskManager.Requester) requesters[i]).getSocket() + ": " + counts[i] + "\n";
		}
		timeString += "Tempo Decorrido: " + time + "s";
		System.out.println(timeString);
		
	}

}
