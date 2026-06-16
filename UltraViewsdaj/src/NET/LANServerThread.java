package NET;

import java.awt.Robot;
import java.io.BufferedOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;

import BLL.BLL_LANForm;
import BLL.BLL_RemoteScreenForm;
import DTO.DTO_ArrayLANImageInforObject;
import GUI.LANForm;
import GUI.ServerChatForm;
import OS.MouseKeyExcuter;
import OS.ScreenCapturer;

public class LANServerThread extends Thread {

	private int port;
	private String pass;
	private LANSocketInfor clientInfor = null;
	private static ServerSocket ss;
	private static Socket s;
	private static InputStream is;
	private static ObjectInputStream ois;
	private static OutputStream os;
	private static ObjectOutputStream oos;
	private static MouseKeyExcuter mouseKeyExcuter;
	private LANServerMessageReceiver messageReceiver;
	private boolean isRunningMessageReceive = false;
	private LANForm lanFormInstance = null;

	public LANServerThread(int port, String pass) {
		this.port = port;
		this.pass = pass;
		messageReceiver = new LANServerMessageReceiver();
		mouseKeyExcuter = new MouseKeyExcuter();
		lanFormInstance = LANForm.GetInstance();
	}

	@Override
	public void run() {
		super.run();
		StartServer();
	}

	public void ResetServer() {
		try {
			isRunningMessageReceive = false;
			messageReceiver = new LANServerMessageReceiver();
			if (oos != null) {
				try {
					oos.reset();
					oos.close();
				} catch (Exception e) {
					// TODO: handle exception
				}
			}
			if (os != null) {
				try {
					os.close();
				} catch (Exception e) {
					// TODO: handle exception
				}
			}
			if (ois != null) {
				try {
					ois.reset();
					ois.close();
				} catch (Exception e) {
					// TODO: handle exception
				}
			}
			if (is != null) {
				try {
					is.reset();
					is.close();
				} catch (Exception e) {
					// TODO: handle exception
				}
			}
			if (s != null) {
				try {
					s.close();
				} catch (Exception e) {
					// TODO: handle exception
				}
			}

			oos = null;
			os = null;
			ois = null;
			is = null;
			s = null;

			ss.close();
			ss = null;
			clientInfor = null;
			arrLANIIO.Clear();
			java.lang.Runtime.getRuntime().gc();
			StartServer();
		} catch (Exception e) {
			System.out.println("Reset server faild");
			lanFormInstance.ShowStatus(lanFormInstance.GetLanguageString("sttResetServerFailed"));
			e.printStackTrace();
		}
	}

	private void StartServer() {
		try {
			try {
				ss = new ServerSocket(port);
			} catch (Exception e) {
				System.out.println(e);
			}
			while (clientInfor == null) {
				// TAT KHUNG CHAT neu co
				try {
					if (ServerChatForm.GetInstance() != null) {
						BLL_LANForm.GetInstance().CloseChatWindow();
					}
				} catch (Exception e) {
					// TODO: handle exception
				}

				System.out.println("Doi client yeu cau ket noi");
				lanFormInstance.ShowStatus(lanFormInstance.GetLanguageString("sttWaitingClientConnect"));
				s = ss.accept();
				System.out.println("Co client ket noi");
				lanFormInstance.ShowStatus(lanFormInstance.GetLanguageString("sttAClientTryingConnect"));
				is = s.getInputStream();
				ois = new ObjectInputStream(is);

				String message = (String) ois.readObject();
				System.out.println("Reading messge");

				if (message.equals("RequireConnect:" + pass) && clientInfor == null) {
					clientInfor = new LANSocketInfor(s.getInetAddress(), s.getPort());
					System.out.println("Pass chinh xac, start sending image to"
							+ clientInfor.getIp().toString() + ":" + clientInfor.getPort());
					lanFormInstance.ShowStatus(lanFormInstance.GetLanguageString("sttCheckedSuccess"));

					os = s.getOutputStream();
					oos = new ObjectOutputStream(os);
					oos.writeObject("XacThucThanhCong");
					oos.reset();

					try {
						BLL_LANForm.GetInstance().OpenChatWindow(port + 1);
						lanFormInstance.ShowStatus(lanFormInstance.GetLanguageString("sttStartSendImg")
								+ clientInfor.getIp().toString() + ":" + clientInfor.getPort());
						System.out.println("Chuan bi gui hinh");
						LoopSendImage();
					} catch (Exception e) {
						BLL_LANForm.GetInstance().AnnounceConnectError("LANServerThread Khong co ket noi!");
						lanFormInstance.ShowStatus(lanFormInstance.GetLanguageString("sttNoConnection"));
						BLL_LANForm.GetInstance().CloseChatWindow();
					}
				} else {
					ois.close();
					is.close();
					s.close();
				}
			}
		} catch (Exception e) {
			System.out.println("Loi roi: " + e.toString());
			lanFormInstance.ShowStatus(lanFormInstance.GetLanguageString("sttStartServerFailed"));
		}
	}

	private DTO_ArrayLANImageInforObject arrLANIIO = null;

	private void LoopSendImage() {
		ScreenCapturer screenCapturer = new ScreenCapturer();
		isRunningMessageReceive = true;
		messageReceiver.start();
		int countFaild = 0;
		while (true) {
			try {
				Thread.sleep(40);
				arrLANIIO = screenCapturer.GetLANScreenCaptureImageArray();
				if (arrLANIIO.arr.size() == 0) {
					continue;
				}
				try {
					oos.writeObject(arrLANIIO);
					arrLANIIO.Clear();
					oos.flush();
					os.flush();
					oos.reset();
					java.lang.Runtime.getRuntime().gc();
				} catch (Exception e) {
					countFaild++;
					if (countFaild >= 10) {
						System.out.println("Send obj to client failed!-Reset Server");
						lanFormInstance.ShowStatus(lanFormInstance.GetLanguageString("sttResetServer"));
						break;
					}
				}
			} catch (Exception ex) {
				System.out.println(ex.toString());
			}
		}
		ResetServer();
	}

	public class LANServerMessageReceiver extends Thread {
		@Override
		public void run() {
			super.run();
			int countFaild = 0;
			while (isRunningMessageReceive) {
				String message = "";
				try {
					message = (String) ois.readObject();
					mouseKeyExcuter.ExcuteByMessage(message);
				} catch (EOFException e) {
					countFaild++;
					if (countFaild >= 10) {
						return;
					}
				} catch (ClassNotFoundException | IOException e) {
					// TODO Auto-generated catch block
				}
			}
		}
	}

	public static void main(String[] args) {
		LANServerThread lanServerThread = new LANServerThread(1999, "ahihi");
		lanServerThread.run();
	}

	public void CloseServer() {
		try {
			isRunningMessageReceive = false;
			if (oos != null) {
				try {
					oos.reset();
					oos.close();
				} catch (Exception e) {
					// TODO: handle exception
				}
			}
			if (os != null) {
				try {
					os.close();
				} catch (Exception e) {
					// TODO: handle exception
				}
			}
			if (ois != null) {
				try {
					ois.reset();
					ois.close();
				} catch (Exception e) {
					// TODO: handle exception
				}
			}
			if (is != null) {
				try {
					is.reset();
					is.close();
				} catch (Exception e) {
					// TODO: handle exception
				}
			}
			if (s != null) {
				try {
					s.close();
				} catch (Exception e) {
					// TODO: handle exception
				}
			}

			oos = null;
			os = null;
			ois = null;
			is = null;
			s = null;

			ss.close();
			ss = null;
			clientInfor = null;
			arrLANIIO.Clear();
			messageReceiver.interrupt();
			java.lang.Runtime.getRuntime().gc();
		} catch (Exception e) {
			// TODO: handle exception
		}
	}
}