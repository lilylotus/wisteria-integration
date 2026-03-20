FROM eclipse-temurin:17-jdk-noble

# ubuntu 24.04 (Noble) ; ubuntu 22.04 (Jammy) ; ubuntu 20.04 (Focal) ; ubuntu 18.04 (Bionic)
# eclipse-temurin:17-jre-jammy / eclipse-temurin:17-jdk-jammy
# eclipse-temurin:17-jre-noble / eclipse-temurin:17-jdk-noble

RUN apt-get update -y \
    && apt-get install -y --no-install-recommends wget tree curl vim iputils-ping locales procps htop telnet tzdata \
    && sed -i 's/# zh_CN.UTF-8 UTF-8/zh_CN.UTF-8 UTF-8/ ; s/# en_US.UTF-8 UTF-8/en_US.UTF-8 UTF-8/' /etc/locale.gen \
    && locale-gen \
    && ln -sf /usr/share/zoneinfo/Asia/Shanghai /etc/localtime \
    && apt-get clean \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd -r eclipse && useradd -G eclipse app \
    && mkdir /data/ && chown app:app /data/

ENV TERM=xterm
ENV TZ=Asia/Shanghai
ENV LANG=en_US.UTF-8

WORKDIR /data/

# 使用非root用户运行，提升安全性
#RUN groupadd -r app && useradd -G app app
USER app

# jhsdb jmap 无权限 ERROR: ptrace(PTRACE_ATTACH, ..) failed for 1: Operation not permitted
# docker run --cap-add=SYS_PTRACE myapp # 添加权限
# jcmd 1 GC.heap_dump heap.hprof
# jcmd 1 GC.heap_info

ENTRYPOINT ["java", "-version"]
