package Node;

import java.io.File;
import java.io.FileFilter;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.RandomAccessFile;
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

import javax.swing.JOptionPane;

import Aux.DownloadTaskManager;
import GUI.GUI;
import Messages.EndOfSend;
import Messages.FileBlockAnswerMessage;
import Messages.FileBlockRequestMessage;
import Messages.FileSearchResult;
import Messages.NewConnectionRequest;
import Messages.WordSearchMessage;

public class Node extends Thread {

	public class Servidor extends Thread {

		private ObjectInputStream in;
		private ObjectOutputStream out;
		private Socket socket;
		Node node;

		public Servidor(Socket socket, Node node) throws IOException {
			this.node = node;
			this.socket = socket;
			out = new ObjectOutputStream(socket.getOutputStream());
			System.out.println("out");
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
			try {
				in = new ObjectInputStream(socket.getInputStream());
			} catch (IOException e) {
				return;
			}
			System.out.println("in");
			while (true) {
				Object temp = null;
				try {
					temp = in.readObject();
					if (temp instanceof NewConnectionRequest)
						System.out.println("Novo pedido de conexão - " + ((NewConnectionRequest) temp));
					else if (temp instanceof WordSearchMessage) {
						System.out.println("Searching");
						FileSearchResult[] send = search((WordSearchMessage) temp);
						for (FileSearchResult e : send) {
							out.writeObject(e);
						}
						out.writeObject(new EndOfSend());
					} else if (temp instanceof FileBlockRequestMessage) {
						FileBlockRequestMessage temp1 = (FileBlockRequestMessage) temp;
						System.out.println("Download de " + temp1);
						node.getPool().execute(() -> handleFileBlock(temp1));
					}
				} catch (ClassNotFoundException | IOException | NoSuchAlgorithmException e) {
//					e.printStackTrace();
				}
			}
		}

		private void handleFileBlock(FileBlockRequestMessage temp) {
			FileBlockRequestMessage request = (FileBlockRequestMessage) temp;
			FileBlockAnswerMessage answer = new FileBlockAnswerMessage(request.getOffset(), node.read(request));
			try {
				out.writeObject(answer);
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}

	private File dir;
	private File[] files;
	private String[] hashes;
	private InetAddress address;
	private int porto;
	ServerSocket ss;
	private ArrayList<ObjectInputStream> inC = new ArrayList<ObjectInputStream>();
	private ArrayList<ObjectOutputStream> outC = new ArrayList<ObjectOutputStream>();
	private ArrayList<Socket> sockets = new ArrayList<Socket>();
	private ExecutorService pool = Executors.newFixedThreadPool(5);
	private GUI gui;

	public Node(String dirPath, int porto) {
		this.porto = porto;
		try {
			ss = new ServerSocket(porto);
		} catch (IOException e) {
			e.printStackTrace();
		}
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
		hashes = new String[files.length];
		for (int i = 0; i != files.length; i++) {
			Scanner scanner;
			try {
				scanner = new Scanner(files[i]);
				byte[] temp = new byte[(int) files[i].length()];
				int j = 0;
				while (scanner.hasNextByte()) {
					temp[j] = scanner.nextByte();
					j++;
				}
				scanner.close();
				MessageDigest md = MessageDigest.getInstance("SHA-256");
				byte[] hash = md.digest(temp);
				hashes[i] = new BigInteger(1, hash).toString(16);
			} catch (NoSuchAlgorithmException | IOException e) {
				e.printStackTrace();
			}
		}
	}

	public GUI getGui() {
		return gui;
	}

	public ExecutorService getPool() {
		return pool;
	}

	public void setGui(GUI gui) {
		this.gui = gui;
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

	private class ServingHelp extends Thread {

		private ServerSocket ss;
		private Node node;

		public ServingHelp(ServerSocket ss, Node node) {
			this.ss = ss;
			this.node = node;
		}

		@Override
		public void run() {
			startServing();
		}

		public void startServing() {
			try {
				while (true) {
					Socket socket = ss.accept();
					if (socket != null) {
						new Servidor(socket, node).start();
					}
				}
			} catch (IOException e) {
				e.printStackTrace();
			}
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
		for (int i = 0; i != files.length; i++) {
			if (files[i].getName().contains(wordSearch.getWordSearch())) {
				res.add(new FileSearchResult(wordSearch, hashes[i], files[i].getName(), (int) files[i].length(),
						this.address, this.porto));

			}
		}
		return res.toArray(new FileSearchResult[0]);
	}

	public void connectToServer(InetAddress ip, int port) throws IOException {
		sockets.add(new Socket(ip, port));
		outC.add(new ObjectOutputStream(sockets.getLast().getOutputStream()));
		inC.add(new ObjectInputStream(sockets.getLast().getInputStream()));
		System.out.println("Nova Conexão - " + sockets.getLast());
		outC.getLast()
				.writeObject(new NewConnectionRequest(sockets.getLast().getInetAddress(), sockets.getLast().getPort()));
	}

	private FileSearchResult[][] separateHashes(FileSearchResult[] list){
		ArrayList<FileSearchResult[]> res = new ArrayList<FileSearchResult[]>();
		for(int i = 0; i != list.length; i ++) {
			if(find(res, list[i].getHash()) < 0) {
				String hash = list[i].getHash();
				ArrayList<FileSearchResult> temp = new ArrayList<FileSearchResult>();
				for(int j = i; j != list.length; j++) {
					if(list[j].getHash().equals(hash))
						temp.add(list[j]);
				}
				res.add(temp.toArray(new FileSearchResult[0]));
			}
		}
		return res.toArray(new FileSearchResult[0][]);
	}
	
	private int find(ArrayList<FileSearchResult[]> temp, String hash) {
		for(int i = 0; i != temp.size(); i++) {
			if(temp.get(i)[0].getHash().equals(hash))
				return i;
		}
		return -1;
	}
	
	public void download(FileSearchResult[] results) {
		FileSearchResult[][] matrix = separateHashes(results);
		FileBlockAnswerMessage[][] answers = new FileBlockAnswerMessage[matrix.length][];
		Thread[] downloads = new Thread[matrix.length];
		for (int z = 0; z != matrix.length; z++) {
			try {
				downloads[z] = new DownloadTaskManager(matrix[z]);
				downloads[z].start();
			} catch (NoSuchAlgorithmException e) {
				e.printStackTrace();
			}
		}
		
		for(int z = 0; z != matrix.length; z++) {
			try {
				downloads[z].join();
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			JOptionPane.showMessageDialog(new JOptionPane(), matrix[z][0].getFilename() + " - " + ((DownloadTaskManager)downloads[z]).getTimeString());
		}

		for (int j = 0; j != answers.length; j++) {
			answers[j] = ((DownloadTaskManager)downloads[j]).getAnswers();
			FileOutputStream out;
			try {
				out = new FileOutputStream(dir.getAbsolutePath() + "/" + matrix[j][0].getFilename());
				for (int i = 0; i != answers[j].length; i++) {
					out.write(answers[j][i].getFileContent());
				}
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		files = dir.listFiles(new FileFilter() {
			public boolean accept(File f) {
				return f.isFile() && f.getName().endsWith("mp3");
			}
		});
		hashes = new String[files.length];
		for (int i = 0; i != files.length; i++) {
			Scanner scanner;
			try {
				scanner = new Scanner(files[i]);
				byte[] temp = new byte[(int) files[i].length()];
				int j = 0;
				while (scanner.hasNextByte()) {
					temp[j] = scanner.nextByte();
					j++;
				}
				scanner.close();
				MessageDigest md = MessageDigest.getInstance("SHA-256");
				byte[] hash = md.digest(temp);
				hashes[i] = new BigInteger(1, hash).toString(16);
			} catch (NoSuchAlgorithmException | IOException e) {
				e.printStackTrace();
			}
		}
	}


	public byte[] read(FileBlockRequestMessage requestedBlock) {
		int temp = 0;
		for (int i = 0; i != hashes.length; i++) {
			if (hashes[i].equals(requestedBlock.getHash())) {
				temp = i;
				break;
			}
		}
		byte[] res = new byte[requestedBlock.getLength()];
		RandomAccessFile file;
		try {
			file = new RandomAccessFile(files[temp], "r");
			file.seek(requestedBlock.getOffset());
			for (int i = 0; i != requestedBlock.getLength(); i++)
				res[i] = file.readByte();
		} catch (IOException e) {

		}
		return res;
	}

	@Override
	public void run() {
		GUI gui = new GUI(this);
		gui.open();
		ServingHelp temp = new ServingHelp(ss, this);
		temp.run();
	}

	@Override
	public String toString() {
		return dir.getName();
	}

}
