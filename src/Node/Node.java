package Node;

import GUI.GUI;
import Messages.*;

import java.io.File;
import java.io.FileFilter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.math.BigInteger;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.UnknownHostException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Node extends Thread {

	public class Servidor extends Thread {

		private ObjectInputStream in;
		private ObjectOutputStream out;
		Node node;

		public Servidor(Socket socket, Node node) throws IOException {
			this.node = node;
			out = new ObjectOutputStream(socket.getOutputStream());
			in = new ObjectInputStream(socket.getInputStream());
			System.out.println("Conectado");
		}

		@Override
		public void run() {
			try {
				serve();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}

		private void serve() throws IOException {
			while (true) {
				Object temp = null;
				try {
					temp = in.readObject();
					System.out.println(temp);
					if (temp instanceof NewConnectionRequest)
						System.out.println("Novo pedido de conexão - " + ((NewConnectionRequest) temp));
					else if (temp instanceof WordSearchMessage) {
						System.out.println("Searching");
						FileSearchResult[] send = search((WordSearchMessage) temp);
						for (FileSearchResult e : send) {
							out.writeObject(e);
						}
						out.writeObject(new EndOfSend());
					}
					else if (temp instanceof FileBlockRequestMessage)
						System.out.println("FileBlock");
				} catch (ClassNotFoundException | IOException | NoSuchAlgorithmException e) {
//					e.printStackTrace();
				}
			}
		}
	}

	

	private File dir;
	private File[] files;
	private InetAddress address;
	private int porto;
	ServerSocket ss;
	private ArrayList<ObjectInputStream> inC = new ArrayList<ObjectInputStream>();
	private ArrayList<ObjectOutputStream> outC = new ArrayList<ObjectOutputStream>();
	private ArrayList<Socket> sockets = new ArrayList<Socket>();
	private ExecutorService pool = Executors.newFixedThreadPool(5);

	public Node(String dirPath, int porto) {
		this.porto = porto;
		try {
			address = InetAddress.getLocalHost();
		} catch (UnknownHostException e) {
			e.printStackTrace();
		}

		dir = new File(dirPath);
		if (!dir.isDirectory())
			throw new IllegalArgumentException();
		files = dir.listFiles(new FileFilter() {
			public boolean accept(File f) {
				return f.isFile() && f.getName().endsWith("mp3");
			}
		});
	}

	public InetAddress getAddress() {
		return address;
	}

	public int getPorto() {
		return porto;
	}

	public File[] getFiles() {
		return files;
	}
	
	public void startServing() throws IOException {
		ServerSocket ss = new ServerSocket(porto);
		try {
			while (true) {
				Socket socket = ss.accept();
				if (socket != null) {
					new Servidor(socket, this).start();
				}
			}
		} finally {
			ss.close();
		}
	}

	public FileSearchResult[] wordSearch(String str) {
		ArrayList<FileSearchResult> res = new ArrayList<FileSearchResult>();
		try {
			for (int i = 0; i != sockets.size(); i++) {
				outC.get(i).writeObject(new WordSearchMessage(str, address, porto));
				while (true) {
					Object temp = inC.get(i).readObject();
					if (temp instanceof EndOfSend)
						break;
					res.add((FileSearchResult) temp);
				}
			}
		} catch (IOException | ClassNotFoundException e) {
			e.printStackTrace();
		}
		return res.toArray(new FileSearchResult[0]);
	}

	public FileSearchResult[] search(WordSearchMessage wordSearch) throws NoSuchAlgorithmException, IOException {
		ArrayList<FileSearchResult> res = new ArrayList<FileSearchResult>();
		for (File f : files) {
			if (f.getName().contains(wordSearch.getWordSearch())) {
				Scanner scanner;
				try {
					scanner = new Scanner(f);
					byte[] temp = new byte[(int) f.length()];
					int i = 0;
					while (scanner.hasNextByte()) {
						temp[i] = scanner.nextByte();
						i++;
					}
					scanner.close();
					MessageDigest md = MessageDigest.getInstance("SHA-256");
					byte[] hash = md.digest(temp);
					String hashStr = new BigInteger(1, hash).toString(16);
					res.add(new FileSearchResult(wordSearch, hashStr, f.getName(), (int) f.length(), this.address, this.porto));
				} catch (NoSuchAlgorithmException | IOException e) {
					e.printStackTrace();
				}
			}
		}
		return res.toArray(new FileSearchResult[0]);
	}

	public void connectToServer(InetAddress ip, int port) throws IOException {
		sockets.add(new Socket(ip, port));
		outC.add(new ObjectOutputStream(sockets.getLast().getOutputStream()));
		inC.add(new ObjectInputStream(sockets.getLast().getInputStream()));
		System.out.println("Nova Conexão - " + sockets.getLast());
		outC.getLast().writeObject(new NewConnectionRequest(sockets.getLast().getInetAddress(),sockets.getLast().getPort()));
	}

	@Override
	public void run() {
		GUI gui = new GUI(this);
		gui.open();
		try {
			this.startServing();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	@Override
	public String toString() {
		return dir.getName();
	}

}
