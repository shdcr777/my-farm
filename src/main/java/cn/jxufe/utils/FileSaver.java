package cn.jxufe.utils;

import cn.jxufe.bean.Message;
import org.springframework.web.multipart.MultipartFile;
import jakarta.servlet.http.HttpServletRequest;
import java.io.File;

public class FileSaver {
    public static Message save(String path, HttpServletRequest request, MultipartFile uploadFile) {
        Message message = new Message();
        try {
            String realPath = request.getServletContext().getRealPath("/");
            if (realPath == null) {
                // fallback: use current working directory + target/classes/static
                realPath = System.getProperty("user.dir") + "/target/classes/static/";
            }
            File folder = new File(realPath, path);
            if (!folder.exists()) {
                folder.mkdirs();
            }

            String fileName = uploadFile.getOriginalFilename();
            if (fileName != null && fileName.contains("/")) {
                fileName = fileName.substring(fileName.lastIndexOf("/") + 1);
            }
            if (fileName != null && fileName.contains("\\")) {
                fileName = fileName.substring(fileName.lastIndexOf("\\") + 1);
            }
            uploadFile.transferTo(new File(folder, fileName));

            message.setCode(0);
            message.setMsg(path + fileName);
        } catch (Exception e) {
            message.setCode(-1);
            message.setMsg("上传失败: " + e.getMessage());
        }
        return message;
    }
}
