# This Dockerfile uses multi-stage builds. The prep stage is used
# to prepare any needed files for use in the final image. This avoids 
# having to do cleanup inside of steps in the final image.
#
# The image is built for linux/amd64 and linux/arm64. The prep stage runs on
# the build host's platform since its output is platform independent, and the
# final stage has no RUN instructions, so no CPU emulation (QEMU) is needed to
# build the non-native platform. Keep it that way: a RUN in the final stage
# fails on hosts without binfmt/QEMU configured.

# Prep Stage
FROM --platform=$BUILDPLATFORM alpine as prep

RUN apk add --no-cache unzip
RUN mkdir /prep /zips
COPY maven/ddf-${project.version}.zip /zips
RUN unzip /zips/ddf-${project.version}.zip -d /prep
RUN mv /prep/ddf-${project.version} /prep/ddf

# Final Image Stage
FROM codice/ddf-base:${docker.ddf.base.version}
LABEL maintainer=codice

ENV APP_HOME=/app
ENV APP_NAME=/ddf
ENV APP_LOG=$APP_HOME/data/log/$APP_NAME.log
ENV INSTALL_FEATURES=profile-standard

COPY --from=prep /prep/ddf $APP_HOME

VOLUME $APP_HOME/data $APP_HOME/deploy $APP_HOME/etc

EXPOSE 8993 8181 8101
