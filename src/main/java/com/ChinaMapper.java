package com;

import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.lib.input.FileSplit;
import java.io.IOException;

public class ChinaMapper extends Mapper<LongWritable, Text, Text, NullWritable> {

    @Override
    protected void map(LongWritable key, Text value, Context context) throws IOException, InterruptedException {
        // 使用标准 API 获取文件名，确保能准确拿到基站ID
        FileSplit inputSplit = (FileSplit) context.getInputSplit();
        String fileName = inputSplit.getPath().getName();

        // 提取基站 ID (前5位)
        String stn = fileName.substring(0, 5);

        String values = value.toString();
        String[] lines = values.split("\\s+");

        // 安全检查
        if (lines.length > 11) {
            String year = lines[0];
            String month = lines[1];
            String day = lines[2];
            String hour = lines[3];
            String temp = lines[4];
            String dew_point_temp = lines[5];
            String pressure = lines[6];
            String wind_direction = lines[7];
            String wind_speed = lines[8];
            String cloud = lines[9];
            String precipitation_1 = lines[10];
            String precipitation_6 = lines[11];

            String line = stn + "," + year + "," + month + "," + day + "," + hour + "," + temp + "," + dew_point_temp
                    + "," + pressure + "," + wind_direction + "," + wind_speed + "," + cloud + "," + precipitation_1 + "," + precipitation_6;

            context.write(new Text(line), NullWritable.get());
        }
    }
}