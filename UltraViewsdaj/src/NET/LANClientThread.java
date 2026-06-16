package NET;

import java.net.*;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.ImageOutputStream;
import javax.imageio.stream.MemoryCacheImageOutputStream;
import javax.swing.ImageIcon;

import BLL.BLL_RemoteScreenForm;
import DTO.DTO_ArrayLANImageInforObject;
import DTO.DTO_LANImageInforObject;
import GUI.RemoteScreenForm;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.io.*;

public class LANClientThread extends Thread {
	public static void main(String[] args) {
		LANClientThread lanClientThread = new LANClientThread("172.26.8.175", 1999, "ahihi");
		lanClientThread.StartClient();
	}

	private String serverIP;
	private int serverPort;
	private String pass;

	private Socket s;
	private OutputStream os;
	private ObjectOutputStream oos;
	private InputStream is;
	private ObjectInputStream ois;

	private boolean isReceivingImage = false;
	private int countFaild = 0;
	private final int maxCountFail = 30;

	public LANClientThread(String serverIP, int serverPort, String pass) {
		this.serverIP = serverIP;
		this.serverPort = serverPort;
		this.pass = pass;
	}

	public void run() {
		StartClient();
		int countXacThucFaild = 0;
		while (!isXacThucThanhCong) {
			countXacThucFaild++;
			try {
				Thread.sleep(30);
			} catch (InterruptedException e) {
				// TODO: handle exception
			}
			if (countXacThucFaild > 200) {
				DestroyClient();
				StartClient();
				countXacThucFaild = 0;
			}
		}
		if (isXacThucThanhCong) {
			System.out.println("Chay client thanh cong!");
			BLL_RemoteScreenForm.GetInstance().OpenChatWindow(serverIP, serverPort + 1);
			try {
				LoopReceiveImage();
			} catch (Exception e) {
				BLL_RemoteScreenForm.GetInstance().AnnounceConnectError("Mat ket noi!");
				BLL_RemoteScreenForm.GetInstance().CloseChatWindow();
			}
		}
	}

	public ThreadGuiNhanYeuCauXacThuc threadGuiNhanYeuCauXacThuc = null;

	public void StartClient() {
		try {
			if (s == null) {
				s = new Socket(serverIP, serverPort);
				if (os == null && oos == null) {
					os = s.getOutputStream();
					oos = new ObjectOutputStream(os);
				}
			}

			if (threadGuiNhanYeuCauXacThuc == null) {
				threadGuiNhanYeuCauXacThuc = new ThreadGuiNhanYeuCauXacThuc();
				threadGuiNhanYeuCauXacThuc.start();
			}
		} catch (Exception e) {
			System.out.println(e);
		}
		isReceivingImage = true;

		remoteScreenForm.ShowStatus(remoteScreenForm.GetLanguageString("sttRequestsent")
				+ serverIP + ":" + serverPort + " pass: " + pass);

		System.out.println("Da gui yeu cau ket noi den: " + serverIP + ":" + serverPort + " pass: " + pass);
	}

	public void DestroyClient() {
		remoteScreenForm.ShowStatus(remoteScreenForm.GetLanguageString("sttDisconnect"));

		System.out.println("Destroy client!");
		isReceivingImage = false;
		isXacThucThanhCong = false;
		try {
			oos.close();
			os.close();
			ois.close();
			is.close();
			s.close();
		} catch (Exception e) {
			// TODO Auto-generated catch block
		}
	}

	public void SetStateReceiveImage(boolean state) {
		isReceivingImage = state;
	}

	public void LoopReceiveImage() {
		countFaild = 0;
		while (isReceivingImage) {
			try {
				ReceiveImage();
			} catch (InterruptedException e) {
				System.out.println("Loi nhan hinh in LoopReceiveImage");
				remoteScreenForm.ShowStatus(remoteScreenForm.GetLanguageString("sttReceiveImgFailed"));
			}
		}
	}

	public DTO_ArrayLANImageInforObject arrLANIIO = null;
	private RemoteScreenForm remoteScreenForm = RemoteScreenForm.GetInstance();

	public void ReceiveImage() throws InterruptedException {
		Thread.sleep(30);
		if (arrLANIIO != null) {
			arrLANIIO.Clear();
		}
		arrLANIIO = null;
		try {
			arrLANIIO = (DTO_ArrayLANImageInforObject) ois.readObject();
		} catch (Exception e) {
			System.out.println("Receive Image Failed!");
			System.out.println(e.toString());
			remoteScreenForm.ShowStatus(remoteScreenForm.GetLanguageString("sttReceiveImgFailed"));
			try {
				// StartClient();
			} catch (Exception e2) {
				// TODO: handle exception
			}
		}
		if (arrLANIIO != null) {
			remoteScreenForm.ShowImageToPanel(arrLANIIO);
			try {
				java.lang.Runtime.getRuntime().gc();
			} catch (Exception e) {
				// TODO: handle exception
			}
			if (countFaild != 0) {
				countFaild = 0;
			}
		} else {
			System.out.println("NULLLLLLL");
			countFaild++;
			Thread.sleep(30);
			if (countFaild > maxCountFail) {
				isReceivingImage = false;
				DestroyClient();
			}
		}
	}

	public void SendMessage(String message) {
		if (s != null && oos != null) {
			try {
				oos.writeObject(message);
				oos.flush();
				oos.reset();
			} catch (Exception e) {
				// TODO: handle exception
			}
		}
	}

	private boolean isXacThucThanhCong = false;

	public class ThreadGuiNhanYeuCauXacThuc extends Thread {
		public ThreadGuiNhanYeuCauXacThuc() {
			// TODO Auto-generated constructor stub
		}

		public boolean isXacThuc = false;
		public boolean dangGet = false;

		@Override
		public void run() {
			super.run();
			System.out.println("Dang gui yeu cau xac thuc len server");
			GetMessageXacThuc getMessageXacThuc = new GetMessageXacThuc();
			getMessageXacThuc.start();
			while (!isXacThuc) {
				try {
					if (!dangGet) {
						oos.writeObject("RequireConnect:" + pass);
						oos.reset();
						dangGet = true;
						Thread.sleep(100);
					}
				} catch (Exception e) {
					System.out.println("Loi xac thuc connect");
					remoteScreenForm.ShowStatus(remoteScreenForm.GetLanguageString("sttValidationErr"));
				}
			}
			java.lang.Runtime.getRuntime().gc();
			System.out.println("Thread stop");
		}

		public class GetMessageXacThuc extends Thread {
			public void run() {
				while (true) {
					if (true) {
						try {
							is = s.getInputStream();
							ois = new ObjectInputStream(is);
							String message = (String) ois.readObject();
							if (message.equals("XacThucThanhCong")) {
								isXacThuc = true;
								isXacThucThanhCong = true;
								remoteScreenForm.ShowStatus(
										remoteScreenForm.GetLanguageString("sttConnectSuccess"));
								return;
							}
						} catch (Exception e) {
							dangGet = false;
						}
					}
				}
			}
		}
	}
}