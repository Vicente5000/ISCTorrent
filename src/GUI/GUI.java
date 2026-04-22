package GUI;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.WindowConstants;

import Aux.ListHelp;
import Messages.FileSearchResult;
import Node.Node;

public class GUI {

	private JFrame frame;
	private Node node;
	private ArrayList<FileSearchResult> fileList = new ArrayList<FileSearchResult>();
	private JList<ListHelp> list = new JList<ListHelp>();
	private DefaultListModel<ListHelp> model = new DefaultListModel<ListHelp>();

	public GUI(Node node) {
		this.node = node;
		node.setGui(this);
		frame = new JFrame("IP: " + node.getAddress() + " Porto: " + node.getPorto());

		// para que o botao de fechar a janela termine a aplicacao
		frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

		addFrameContent();

		// para que a janela se redimensione de forma a ter todo o seu conteudo visivel
		frame.pack();
	}

	public void open() {
		// para abrir a janela (torna-la visivel)
		frame.setVisible(true);
	}

	private void search(String word) {
		fileList = new ArrayList<FileSearchResult>();
		for(FileSearchResult fsr : node.wordSearch(word))
			fileList.add(fsr);
		model.removeAllElements();
		for(ListHelp result : ListHelp.create(fileList.toArray(new FileSearchResult[0])))
			model.addElement(result);
		list.setModel(model);
		
	}

	private void addFrameContent() {
		/*
		 * para organizar o conteudo em grelha (linhas x colunas) se um dos valores for
		 * zero, o numero de linhas ou colunas (respetivamente) fica indefinido, e estas
		 * sao acrescentadas automaticamente
		 */
		JFrame popup = new JFrame("Conectar");
		JLabel labelAddress = new JLabel("Endereço: ");
		JTextField textAddress = new JTextField();
		textAddress.setPreferredSize(new Dimension(80, 20));
		JLabel labelPort = new JLabel("Porta: ");
		JTextField textPort = new JTextField();
		textPort.setPreferredSize(new Dimension(80, 20));
		JButton buttonCancel = new JButton("Cancelar");
		buttonCancel.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				textPort.setText("");
				popup.setVisible(false);
			}
		});
		JButton buttonOK = new JButton("OK");
		popup.setLayout(new FlowLayout());
		popup.add(labelAddress);
		popup.add(textAddress);
		popup.add(labelPort);
		popup.add(textPort);
		popup.add(buttonCancel);
		popup.add(buttonOK);
		frame.setLayout(new BorderLayout());

		JPanel gridPanel1 = new JPanel();
		gridPanel1.setLayout(new GridLayout(1, 3));

		JLabel label = new JLabel("Texto a procurar:");
		gridPanel1.add(label);

		JTextField text = new JTextField();
		buttonOK.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				try {
					node.connectToServer(InetAddress.getByName(textAddress.getText()), Integer.parseInt(textPort.getText()));
				} catch (NumberFormatException | IOException e1) {
					// TODO Auto-generated catch block
					e1.printStackTrace();
				} 
				textPort.setText("");
				popup.setVisible(false);
				search(text.getText());
			}
		});
		gridPanel1.add(text);

		JButton buttonSearch = new JButton("Procurar");
		gridPanel1.add(buttonSearch);

		buttonSearch.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				search(text.getText());
			}
		});
		frame.add(gridPanel1, BorderLayout.NORTH);
		frame.add(list, BorderLayout.CENTER);
		JPanel gridPanel3 = new JPanel();
		gridPanel3.setLayout(new GridLayout(2, 1));
		JButton buttonDownload = new JButton("Descarregar");
		buttonDownload.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				List<ListHelp> temp = list.getSelectedValuesList();
				int count = 0;
				int i = 0;
				ArrayList<FileSearchResult> res = new ArrayList<FileSearchResult>();
				while(i != fileList.size()) {
					if(containsHash(fileList.get(i).getHash(), temp)){
						res.add(fileList.get(i));
						System.out.println(res.getLast());
						count ++;
					}
					i ++;
				}
				node.download(res.toArray(new FileSearchResult[0]));
			}
		});
		gridPanel3.add(buttonDownload);
		JButton buttonConnect = new JButton("Ligar a nó");
		gridPanel3.add(buttonConnect);
		buttonConnect.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				popup.pack();
				popup.setVisible(true);
				textAddress.setText("localhost");
			}
		});
		frame.add(gridPanel3, BorderLayout.EAST);
	}
	
	private boolean containsHash(String hash, List<ListHelp> lh) {
		for(int i = 0 ; i != lh.size(); i++) {
			if(lh.get(i).getHash().equals(hash))
				return true;
		}
		return false;
	}

}