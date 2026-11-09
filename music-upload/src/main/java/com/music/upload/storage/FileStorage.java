package com.music.upload.storage;

import java.io.InputStream;

/**
 * 文件存储抽象。OSS 与本地目录两种实现按 music.upload.storage-type 二选一。
 */
public interface FileStorage {

    /**
     * @param objectKey 服务端生成的对象键，包含目录与扩展名
     * @return 可直接访问的 URL
     */
    String upload(InputStream in, String objectKey, String contentType);

    /** 删除对象；对象不存在时不应抛异常 */
    void delete(String objectKey);
}
