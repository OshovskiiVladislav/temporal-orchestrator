package com.bad.company.chat.server.activity;

import com.bad.company.media.generated.DownloadRequest;
import com.bad.company.media.generated.DownloadResponse;
import com.bad.company.media.generated.TranscribeRequest;
import com.bad.company.media.generated.TranscribeResponse;
import com.bad.company.media.generated.UploadRequest;
import com.bad.company.media.generated.WatermarkRequest;
import io.temporal.activity.ActivityInterface;

import io.temporal.activity.ActivityMethod;

@ActivityInterface
public interface MediaTaskActivity {

    @ActivityMethod
    DownloadResponse download(DownloadRequest request);

    @ActivityMethod
    void applyWatermark(WatermarkRequest request);

    @ActivityMethod
    TranscribeResponse transcribeAudio(TranscribeRequest request);

    @ActivityMethod
    void upload(UploadRequest request);

}