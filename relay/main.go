// Command relay, tek bir RTSP kamerasının videosunu yeniden sıkıştırmadan parçalı MP4'e çevirir.
//
// Ağ portu açmaz, dosya okumaz. Adres (kullanıcı adı ve şifreyle) stdin'den tek satır olarak gelir;
// böylece süreç listesinde görünmez. stdout'a önce tarayıcı için MIME türü, ardından MP4 yazılır.
// stdin kapanırsa (uygulama öldüyse) süreç de biter.
package main

import (
	"bufio"
	"errors"
	"io"
	"os"
	"strings"
	"time"

	"github.com/AlexxIT/go2rtc/pkg/core"
	"github.com/AlexxIT/go2rtc/pkg/mp4"
	"github.com/AlexxIT/go2rtc/pkg/rtsp"
)

func main() {
	input := bufio.NewReader(os.Stdin)
	line, err := input.ReadString('\n')
	if err != nil {
		os.Exit(2)
	}
	go func() {
		_, _ = io.Copy(io.Discard, input)
		os.Exit(0)
	}()
	if err := run(strings.TrimSpace(line)); err != nil {
		// Hata iletisi adresi içerebilir; yalnızca kısa bir sınıf yazılır.
		_, _ = os.Stderr.WriteString("stream\n")
		os.Exit(1)
	}
}

func run(address string) error {
	client := rtsp.NewClient(address)
	client.Timeout = 10 * time.Second
	client.UserAgent = "Nobet"
	if err := client.Dial(); err != nil {
		return err
	}
	defer client.Close()
	if err := client.Describe(); err != nil {
		return err
	}

	consumer := mp4.NewConsumer(nil)
	var codecs []*core.Codec
	for _, media := range client.GetMedias() {
		if media.Kind != core.KindVideo || media.Direction != core.DirectionRecvonly {
			continue
		}
		for _, codec := range media.Codecs {
			if codec.Name != core.CodecH264 && codec.Name != core.CodecH265 {
				continue
			}
			track, err := client.GetTrack(media, codec)
			if err != nil {
				return err
			}
			if err = consumer.AddTrack(media, codec, track); err != nil {
				return err
			}
			codecs = []*core.Codec{track.Codec}
			break
		}
		if codecs != nil {
			break
		}
	}
	if codecs == nil {
		return errors.New("no video")
	}

	failed := make(chan error, 1)
	go func() {
		err := client.Start()
		if err == nil {
			err = io.EOF
		}
		failed <- err
	}()
	go func() {
		if _, err := os.Stdout.WriteString(mp4.ContentType(codecs) + "\n"); err != nil {
			failed <- err
			return
		}
		_, err := consumer.WriteTo(os.Stdout)
		failed <- err
	}()
	return <-failed
}
