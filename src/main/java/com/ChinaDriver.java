package com;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;

public class ChinaDriver {
    public static void main(String[] args) {
        // 【配置】不设置 YARN，默认即为 Local 模式
        Configuration conf = new Configuration();
        conf.set("mapreduce.framework.name", "yarn");
        conf.set("yarn.resourcemanager.hostname", "master");
        conf.set("mapreduce.app-submission.cross-platform", "true");
        Job job = null;

        try {
            // 读取 Linux 本地的 filename.txt
            BufferedReader br = new BufferedReader(new FileReader("/home/filename.txt"));
            String line = null;
            ArrayList<Path> list = new ArrayList<>();

            while((line=br.readLine())!=null){
                if(line.trim().length() > 0){
                    list.add(new Path(line));
                }
            }
            br.close();

            Path[] inputPath = list.toArray(new Path[0]);
            System.out.println("Total input paths loaded: " + inputPath.length);

            job = Job.getInstance(conf);

            job.setJarByClass(ChinaDriver.class);
            job.setJobName("ChinaDriver_Local"); // 改个名字方便区分

            job.setMapperClass(ChinaMapper.class);
            job.setReducerClass(ChinaReducer.class);

            job.setMapOutputKeyClass(Text.class);
            job.setMapOutputValueClass(NullWritable.class);

            job.setOutputKeyClass(Text.class);
            job.setOutputValueClass(NullWritable.class);

            // 设置输入路径
            FileInputFormat.setInputPaths(job, inputPath);

            // 设置输出路径
            FileOutputFormat.setOutputPath(job, new Path("hdfs://master:9000/china_all/"));

            System.exit(job.waitForCompletion(true) ? 0 : 1);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}