package ui;

import service.QuanLyThietKeVien;
import java.io.File;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.UIManager;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JFrame;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import model.ThietKeVien;
import model.ThietKeVienDoHoa;
import model.ThietKeVienUIUX;

import java.util.ArrayList;

public class MainFrame extends JFrame {
    private QuanLyThietKeVien quanLyTKV = new QuanLyThietKeVien();

    private ArrayList<ThietKeVien> danhSachHienTai = new ArrayList<>();

    private final String FILE_NAME = "thietkevien.txt";

    private JComboBox<String> cboLoaiTKV;

    private JTextField txtMaTKV, txtHoTen, txtNgaySinh, txtSoDT, txtChuyenNganh, txtPhanMemChinh, txtSoNamKN,
            txtLuongCoBan, txtChiSo1, txtChiSo2, txtTimKiem;

    private JLabel lblChiSo1, lblChiSo2, lblSummary;

    private JButton btnThem, btnSua, btnXoa, btnLamMoi, btnSapXep, btnTimKiem, btnAbout, btnXuatCSV;

    private JTable table;

    private DefaultTableModel tableModel;

    public MainFrame() {
        setIconImage(createAppIcon());
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        setTitle("Quan Ly Thiet Ke Vien");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // BorderLayout.NORTH(Form nhập liệu)
        JPanel pnlForm = new JPanel(new GridLayout(6, 4, 10, 10));
        pnlForm.setBorder(BorderFactory.createTitledBorder("Thong tin thiet ke vien"));

        cboLoaiTKV = new JComboBox<>(new String[] { "Thiet ke vien Do hoa", "Thiet ke vien UI/UX" });
        txtMaTKV = new JTextField();
        txtHoTen = new JTextField();
        txtNgaySinh = new JTextField();
        txtSoDT = new JTextField();
        txtChuyenNganh = new JTextField();
        txtPhanMemChinh = new JTextField();
        txtSoNamKN = new JTextField();
        txtLuongCoBan = new JTextField();
        txtChiSo1 = new JTextField();
        txtChiSo2 = new JTextField();
        txtTimKiem = new JTextField(15);

        lblChiSo1 = new JLabel("So An Pham:");
        lblChiSo2 = new JLabel("Thuong Moi An Pham:");

        pnlForm.add(new JLabel("Loai TKV:"));
        pnlForm.add(cboLoaiTKV);
        pnlForm.add(new JLabel("Ma TKV:"));
        pnlForm.add(txtMaTKV);
        pnlForm.add(new JLabel("Ho Ten:"));
        pnlForm.add(txtHoTen);
        pnlForm.add(new JLabel("Ngay Sinh:"));
        pnlForm.add(txtNgaySinh);
        pnlForm.add(new JLabel("So DT:"));
        pnlForm.add(txtSoDT);
        pnlForm.add(new JLabel("Chuyen Nganh:"));
        pnlForm.add(txtChuyenNganh);
        pnlForm.add(new JLabel("Phan Mem Chinh:"));
        pnlForm.add(txtPhanMemChinh);
        pnlForm.add(new JLabel("So Nam KN:"));
        pnlForm.add(txtSoNamKN);
        pnlForm.add(new JLabel("Luong Co Ban:"));
        pnlForm.add(txtLuongCoBan);
        pnlForm.add(lblChiSo1);
        pnlForm.add(txtChiSo1);

        pnlForm.add(lblChiSo2);
        pnlForm.add(txtChiSo2);
        pnlForm.add(new JLabel(""));
        pnlForm.add(new JLabel(""));

        add(pnlForm, BorderLayout.NORTH);

        // BorderLayout.CENTER(Thanh nút chức năng & Bảng dữ liệu)
        JPanel pnlCenter = new JPanel(new BorderLayout(5, 5));

        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));

        btnThem = new JButton("Them");
        btnSua = new JButton("Sua");
        btnXoa = new JButton("Xoa");
        btnLamMoi = new JButton("Lam Moi");
        btnSapXep = new JButton("Sap Xep");
        btnTimKiem = new JButton("Tim Kiem");
        btnXuatCSV = new JButton("Xuat Excel");

        pnlButtons.add(btnThem);
        pnlButtons.add(btnSua);
        pnlButtons.add(btnXoa);
        pnlButtons.add(btnLamMoi);
        pnlButtons.add(btnSapXep);
        pnlButtons.add(new JLabel("Tim theo ten:"));
        pnlButtons.add(txtTimKiem);
        pnlButtons.add(btnTimKiem);
        pnlButtons.add(btnXuatCSV);

        pnlCenter.add(pnlButtons, BorderLayout.NORTH);

        String[] columns = { "Ma TKV", "Ho ten", "Ngay sinh", "So DT", "Chuyen nganh", "Phan mem", "So nam KN",
                "Luong CB", "Chi so rieng", "Thuong/Phu cap", "Thuc linh" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollTable = new JScrollPane(table);

        pnlCenter.add(scrollTable, BorderLayout.CENTER);

        add(pnlCenter, BorderLayout.CENTER);

        JPanel pnlFooter = new JPanel(new GridLayout(2, 1, 0, 4));
        pnlFooter.setBorder(BorderFactory.createEmptyBorder(4, 10, 6, 10));

        lblSummary = new JLabel("Tong so TKV: 0  |  Tong quy luong thuc linh: 0 VND");
        lblSummary.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblSummary.setForeground(new Color(25, 118, 210));

        JPanel pnlAuthorRow = new JPanel(new BorderLayout());
        JLabel lblAuthor = new JLabel("Developed by Nguyen Manh Tien | github.com/Tiennguyen247/QuanLyTKV");
        lblAuthor.setForeground(new Color(90, 90, 90));
        btnAbout = new JButton("About");

        pnlAuthorRow.add(lblAuthor, BorderLayout.WEST);
        pnlAuthorRow.add(btnAbout, BorderLayout.EAST);

        pnlFooter.add(lblSummary);
        pnlFooter.add(pnlAuthorRow);
        add(pnlFooter, BorderLayout.SOUTH);

        quanLyTKV.docFile(FILE_NAME);
        loadTable(quanLyTKV.getDanhSachTKV());
        initEvents();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                quanLyTKV.ghiFile(FILE_NAME);
                System.exit(0);
            }
        });
    }

    private void capNhatNhanTheoLoai() {
        if (cboLoaiTKV.getSelectedIndex() == 0) {
            lblChiSo1.setText("So An Pham:");
            lblChiSo2.setText("Thuong Moi An Pham:");
        } else {
            lblChiSo1.setText("So Du An App/Web:");
            lblChiSo2.setText("Phu Cap Nghien Cuu UX:");
        }
    }

    private ThietKeVien getFormTKV() {
        String maTKV = txtMaTKV.getText().trim();
        String hoTen = txtHoTen.getText().trim();
        String ngaySinh = txtNgaySinh.getText().trim();
        String soDT = txtSoDT.getText().trim();
        String chuyenNganh = txtChuyenNganh.getText().trim();
        String phanMemChinh = txtPhanMemChinh.getText().trim();
        int soNamKN;
        double luongCoBan;

        if (maTKV.isEmpty() || hoTen.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui long nhap Ma TKV va Ho ten!");
            return null;
        }

        String allText = maTKV + hoTen + ngaySinh + soDT + chuyenNganh + phanMemChinh;
        if (allText.contains(";")) {
            JOptionPane.showMessageDialog(this, "Du lieu khong duoc chua ky tu dau cham phay (;)!");
            return null;
        }

        if (!ngaySinh.isEmpty() && !ngaySinh.matches("^\\d{2}/\\d{2}/\\d{4}$")) {
            JOptionPane.showMessageDialog(this, "Ngay sinh phai dung dinh dang dd/MM/yyyy (VD: 24/07/2006)!");
            return null;
        }

        if (!soDT.isEmpty() && !soDT.matches("^0\\d{9}$")) {
            JOptionPane.showMessageDialog(this, "So dien thoai phai gom 10 chu so va bat dau bang so 0!");
            return null;
        }
        try {
            soNamKN = Integer.parseInt(txtSoNamKN.getText().trim());

            if (soNamKN < 0) {
                JOptionPane.showMessageDialog(this, "Loi: So nam kinh nghiem phai lon hon hoac bang 0!");
                return null;
            }

            luongCoBan = Double.parseDouble(txtLuongCoBan.getText().trim());

            if (luongCoBan <= 0) {
                JOptionPane.showMessageDialog(this, "Loi: Luong co ban phai lon hon 0!");
                return null;
            }

            int chiSo1 = Integer.parseInt(txtChiSo1.getText().trim());
            double chiSo2 = Double.parseDouble(txtChiSo2.getText().trim());
            if (chiSo1 < 0 || chiSo2 < 0) {
                JOptionPane.showMessageDialog(this, "Cac chi so rieng phai >= 0!");
                return null;
            }

            if (cboLoaiTKV.getSelectedIndex() == 0) {
                return new ThietKeVienDoHoa(maTKV, hoTen, ngaySinh, soDT, chuyenNganh,
                        phanMemChinh, soNamKN, luongCoBan, chiSo1, chiSo2);
            } else {
                return new ThietKeVienUIUX(maTKV, hoTen, ngaySinh, soDT, chuyenNganh,
                        phanMemChinh, soNamKN, luongCoBan, chiSo1, chiSo2);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Vui long nhap dung dinh dang so cho kinh nghiem, luong va chi so rieng!");
            return null;
        }
    }

    private void initEvents() {
        cboLoaiTKV.addActionListener(e -> capNhatNhanTheoLoai());

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row != -1) {
                    String ma = tableModel.getValueAt(row, 0).toString();
                    ThietKeVien tkv = quanLyTKV.timKiemTheoMa(ma);
                    if (tkv != null) {
                        txtMaTKV.setText(tkv.getMaTKV());
                        txtHoTen.setText(tkv.getHoTen());
                        txtNgaySinh.setText(tkv.getNgaySinh());
                        txtSoDT.setText(tkv.getSoDT());
                        txtChuyenNganh.setText(tkv.getChuyenNganh());
                        txtPhanMemChinh.setText(tkv.getPhanMemChinh());
                        txtSoNamKN.setText(String.valueOf(tkv.getSoNamKN()));
                        txtLuongCoBan.setText(String.format("%.0f", tkv.getLuongCoBan()));

                        if (tkv instanceof ThietKeVienDoHoa) {
                            cboLoaiTKV.setSelectedIndex(0);
                            ThietKeVienDoHoa dh = (ThietKeVienDoHoa) tkv;
                            txtChiSo1.setText(String.valueOf(dh.getSoAnPham()));
                            txtChiSo2.setText(String.format("%.0f", dh.getThuongMoiAnPham()));
                        } else if (tkv instanceof ThietKeVienUIUX) {
                            cboLoaiTKV.setSelectedIndex(1);
                            ThietKeVienUIUX ux = (ThietKeVienUIUX) tkv;
                            txtChiSo1.setText(String.valueOf(ux.getSoDuAnAppWeb()));
                            txtChiSo2.setText(String.format("%.0f", ux.getPhuCapNghienCuuUX()));
                        }

                        txtMaTKV.setEditable(false);
                    }
                }
            }
        });

        btnThem.addActionListener(e -> {
            ThietKeVien tkv = getFormTKV();
            if (tkv != null) {
                if (quanLyTKV.themTKV(tkv)) {
                    quanLyTKV.ghiFile(FILE_NAME);
                    loadTable(quanLyTKV.getDanhSachTKV());
                    clearForm();
                    JOptionPane.showMessageDialog(this, "Them thanh cong!");
                } else {
                    JOptionPane.showMessageDialog(this, "Ma TKV da ton tai!");
                }
            }
        });

        btnSua.addActionListener(e -> {
            ThietKeVien tkv = getFormTKV();
            if (tkv != null) {
                if (quanLyTKV.suaTKV(tkv.getMaTKV(), tkv)) {
                    quanLyTKV.ghiFile(FILE_NAME);
                    loadTable(quanLyTKV.getDanhSachTKV());
                    clearForm();
                    JOptionPane.showMessageDialog(this, "Cap nhat bang thanh cong!");
                } else {
                    JOptionPane.showMessageDialog(this, "Khong tim thay Ma TKV can sua!");
                }
            }
        });

        btnXoa.addActionListener(e -> {
            String maTKV = txtMaTKV.getText().trim();
            if (maTKV.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui long nhap Ma TKV can xoa!");
                return;
            }

            int result = JOptionPane.showConfirmDialog(this, "Ban co chac muon xoa TKV nay?", "Xac nhan",
                    JOptionPane.YES_NO_OPTION);
            if (result == JOptionPane.YES_OPTION) {
                if (quanLyTKV.xoaTKV(maTKV)) {
                    quanLyTKV.ghiFile(FILE_NAME);
                    loadTable(quanLyTKV.getDanhSachTKV());
                    clearForm();
                    JOptionPane.showMessageDialog(this, "Xoa thanh cong!");
                } else {
                    JOptionPane.showMessageDialog(this, "Khong tim thay Ma TKV can xoa!");
                }
            }
        });

        btnLamMoi.addActionListener(e -> {
            clearForm();
            loadTable(quanLyTKV.getDanhSachTKV());
        });

        btnSapXep.addActionListener(e -> {
            quanLyTKV.sapXepTheoLuongGiamDan();
            loadTable(quanLyTKV.getDanhSachTKV());
        });

        btnTimKiem.addActionListener(e -> {
            String tuKhoa = txtTimKiem.getText().trim();
            loadTable(quanLyTKV.timKiemTheoTen(tuKhoa));
        });

        btnAbout.addActionListener(e -> {
            JOptionPane.showMessageDialog(this,
                    "QuanLyTKV - Designer Management Desktop App\n" +
                            "Version: 1.1 (Windows Desktop Edition)\n" +
                            "Tech Stack: Java SE, Java Swing, 3-Layer Architecture\n" +
                            "Author: Nguyen Manh Tien\n" +
                            "GitHub: https://github.com/Tiennguyen247/QuanLyTKV",
                    "About QuanLyTKV",
                    JOptionPane.INFORMATION_MESSAGE);
        });

        txtTimKiem.addActionListener(e -> btnTimKiem.doClick());

        btnXuatCSV.addActionListener(e -> {
            if (danhSachHienTai.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Danh sach rong, khong co du lieu de xuat!");
                return;
            }
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Luu bao cao danh sach Thiet Ke Vien");
            fileChooser.setSelectedFile(new File("DanhSachThietKeVien.csv"));
            fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));

            int userSelection = fileChooser.showSaveDialog(this);
            if (userSelection == JFileChooser.APPROVE_OPTION) {
                File fileToSave = fileChooser.getSelectedFile();
                String path = fileToSave.getAbsolutePath();
                if (!path.toLowerCase().endsWith(".csv")) {
                    path += ".csv";
                }
                if (quanLyTKV.xuatFileCSV(path, danhSachHienTai)) {
                    JOptionPane.showMessageDialog(this, "Xuat bao cao Excel (.csv) thanh cong!\nDuong dan: " + path);
                } else {
                    JOptionPane.showMessageDialog(this, "Xuat file that bai!");
                }
            }
        });
    }

    private void loadTable(ArrayList<ThietKeVien> danhSachTKV) {
        this.danhSachHienTai = danhSachTKV;
        tableModel.setRowCount(0);
        double tongQuyLuong = 0;
        for (ThietKeVien tkv : danhSachTKV) {
            double thucLinh = tkv.tinhThuNhap();

            String chiSo1Str = "-";
            String chiSo2Str = "-";
            if (tkv instanceof ThietKeVienDoHoa) {
                ThietKeVienDoHoa dh = (ThietKeVienDoHoa) tkv;
                chiSo1Str = dh.getSoAnPham() + " an pham";
                chiSo2Str = String.format("%.0f", dh.getThuongMoiAnPham());
            } else if (tkv instanceof ThietKeVienUIUX) {
                ThietKeVienUIUX ux = (ThietKeVienUIUX) tkv;
                chiSo1Str = ux.getSoDuAnAppWeb() + " du an";
                chiSo2Str = String.format("%.0f", ux.getPhuCapNghienCuuUX());
            }

            tongQuyLuong += thucLinh;
            Object[] rowData = {
                    tkv.getMaTKV(),
                    tkv.getHoTen(),
                    tkv.getNgaySinh(),
                    tkv.getSoDT(),
                    tkv.getChuyenNganh(),
                    tkv.getPhanMemChinh(),
                    tkv.getSoNamKN(),
                    String.format("%.0f", tkv.getLuongCoBan()),
                    chiSo1Str,
                    chiSo2Str,
                    String.format("%.0f", thucLinh)
            };
            tableModel.addRow(rowData);
        }
        if (lblSummary != null) {
            lblSummary.setText(String.format("Tong so TKV: %d  |  Tong quy luong thuc linh: %,.0f VND",
                    danhSachTKV.size(), tongQuyLuong));
        }
        txtMaTKV.setEditable(true);
    }

    private void clearForm() {
        cboLoaiTKV.setSelectedIndex(0);
        txtMaTKV.setText("");
        txtHoTen.setText("");
        txtNgaySinh.setText("");
        txtSoDT.setText("");
        txtChuyenNganh.setText("");
        txtPhanMemChinh.setText("");
        txtSoNamKN.setText("");
        txtLuongCoBan.setText("");
        txtChiSo1.setText("");
        txtChiSo2.setText("");
        txtTimKiem.setText("");
        txtMaTKV.setEditable(true);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }

    private Image createAppIcon() {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(25, 118, 210));
        g2.fillRoundRect(4, 4, 56, 56, 16, 16);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
        g2.drawString("TKV", 11, 40);
        g2.dispose();
        return img;
    }
}
