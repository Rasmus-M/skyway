import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.image.BufferedImage;
import java.awt.image.IndexColorModel;
import java.awt.image.Raster;
import java.io.File;
import java.io.FileWriter;

/**
 * Created by Rasmus on 01-05-2016.
 */
public class Coltabs {

    public static void main(String[] args) {

        char[] standardColorTable = "011212122323343434565656676778787880F1F3F5F7A0F1E0E0E0E0E0E0E0E0".toCharArray();

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(
            new FileNameExtensionFilter("Image Files", "png", "jpg", "jpeg", "gif")
        );
        fileChooser.setMultiSelectionEnabled(false);
        fileChooser.setCurrentDirectory(new File("."));
        if (fileChooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            String fileName = file.getName();
            int p = fileName.lastIndexOf(".");
            if (p != -1) {
                fileName = fileName.substring(0, p);
            }
            try {
                BufferedImage image = ImageIO.read(file);
                int width = image.getWidth();
                int height = image.getHeight();
                System.out.println("Width=" + width + ", Height=" + height);
                if (width == 8) {
                    Raster raster = image.getRaster();
                    IndexColorModel colorModel = image.getColorModel() instanceof IndexColorModel ? (IndexColorModel) image.getColorModel() : null;
                    if (colorModel != null && colorModel.getMapSize() == 16) {
                        int[] pixel = new int[1];
                        StringBuilder out = new StringBuilder();
                        for (int y = 0; y < height; y++) {
                            char[] rowColorTable = "X0000000000000000000000000000000000XYYYYYYYYXXXXXXXXXXXXXXXXXXXX".toCharArray();
                            for (int x = 0; x < width; x++) {
                                raster.getPixel(x, y, pixel);
                                char pos = Integer.toHexString(x + 1).toUpperCase().charAt(0);
                                char color = Integer.toHexString(pixel[0]).toUpperCase().charAt(0);
                                for (int i = 0; i < standardColorTable.length; i++) {
                                    if (standardColorTable[i] == pos && rowColorTable[i]== '0') {
                                        rowColorTable[i] = color;
                                    }
                                }
                                if (x == 0 || x == 2 || x == 4 || x == 6) {
                                    rowColorTable[36 + x] = color == '1' ? 'F' : color;
                                    rowColorTable[36 + x + 1] = color;
                                }
                            }
                            for (int j = 0; j < rowColorTable.length; j ++) {
                                if (rowColorTable[j] == 'X') {
                                    rowColorTable[j] = standardColorTable[j];
                                }
                            }
                            for (int j = 0; j < rowColorTable.length; j += 2) {
                                if (j % 16 == 0) {
                                    out.append("       BYTE ");
                                }
                                out.append(">").append(rowColorTable[j]).append(rowColorTable[j + 1]);
                                if (j % 16 == 14) {
                                    out.append("\n");
                                }
                                else {
                                    out.append(",");
                                }
                            }
                        }
                        System.out.printf(out.toString());
                        fileChooser.setSelectedFile(new File(fileName + ".a99"));
                        fileChooser.setFileFilter(
                            new FileNameExtensionFilter("TMS9900 Assembly Files", "a99")
                        );
                        fileChooser.setMultiSelectionEnabled(false);
                        if (fileChooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {
                            File outputFile = fileChooser.getSelectedFile();
                            FileWriter fileWriter = new FileWriter(outputFile);
                            fileWriter.write(out.toString());
                            fileWriter.close();
                        }
                    } else {
                        throw new Exception("Color model must be 16 color indexed");
                    }
                }
                else {
                    throw new Exception("Width must be 8");
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, file.getName() + ": " + e.getMessage(), "Coltabs", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }
}
