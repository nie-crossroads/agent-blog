package com.blog.service;

import com.blog.common.BizException;
import com.blog.common.ErrorCode;
import com.blog.common.IdGenerator;
import com.blog.entity.Music;
import com.blog.mapper.MusicMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class MusicService {
    @Resource
    private MusicMapper musicMapper;
    @Resource
    private LogService logService;

    public List<Music> list() {
        return musicMapper.selectAll();
    }

    public List<Music> frontList() {
        return musicMapper.selectVisible();
    }

    public Long saveFromCadenza(Music music) {
        music.setId(null);
        music.setLrc(null);
        music.setName(music.getName().trim());
        music.setAuthor(trimToNull(music.getAuthor()));
        music.setUrl(music.getUrl().trim());
        music.setCover(trimToNull(music.getCover()));
        if (music.getStatus() != null && music.getStatus() != 0 && music.getStatus() != 1) {
            logService.recordFail("添加音乐", ErrorCode.PARAM_INVALID.getMessage());
            throw new BizException(ErrorCode.PARAM_INVALID);
        }
        if (musicMapper.countByNameAndAuthor(music.getName(), music.getAuthor()) > 0) {
            logService.recordFail("添加音乐", ErrorCode.MUSIC_EXISTS.getMessage());
            throw new BizException(ErrorCode.MUSIC_EXISTS);
        }
        Long id = save(music);
        logService.record("添加音乐", "成功", musicLabel(music));
        return id;
    }

    public Long save(Music music) {
        music.setName(music.getName().trim());
        music.setAuthor(trimToNull(music.getAuthor()));
        music.setUrl(music.getUrl().trim());
        music.setCover(trimToNull(music.getCover()));
        music.setLrc(trimToNull(music.getLrc()));
        if (music.getStatus() == null) {
            music.setStatus(1);
        }
        if (music.getId() == null) {
            music.setId(IdGenerator.nextId());
            musicMapper.insert(music);
        } else {
            musicMapper.update(music);
        }
        return music.getId();
    }

    public void delete(Long id) {
        musicMapper.deleteById(id);
    }

    private static String musicLabel(Music music) {
        if (!StringUtils.hasText(music.getAuthor())) {
            return music.getName();
        }
        return music.getName() + " / " + music.getAuthor();
    }

    private static String trimToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }
}
