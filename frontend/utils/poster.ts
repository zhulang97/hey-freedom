export function generatePoster(options: {
  days: number
  birthday: string
  retirementDate: string
  lifeProgress: number
  retirementProgress: number
}): Promise<string> {
  return new Promise((resolve, reject) => {
    const ctx = uni.createCanvasContext('poster-canvas')
    
    const width = 375
    const height = 600
    
    const gradient = ctx.createLinearGradient(0, 0, 0, height)
    gradient.addColorStop(0, '#F5E6D3')
    gradient.addColorStop(1, '#FAFAFA')
    ctx.setFillStyle(gradient)
    ctx.fillRect(0, 0, width, height)
    
    ctx.setFillStyle('#333333')
    ctx.setFontSize(32)
    ctx.setTextAlign('center')
    ctx.fillText('喂自由', width / 2, 80)
    
    ctx.setFillStyle('#666666')
    ctx.setFontSize(16)
    ctx.fillText('距离自由还有', width / 2, 140)
    
    ctx.setFillStyle('#7BA7BC')
    ctx.setFontSize(64)
    ctx.setTextAlign('center')
    ctx.fillText(`${options.days}`, width / 2, 220)
    
    ctx.setFillStyle('#333333')
    ctx.setFontSize(20)
    ctx.fillText('天', width / 2, 260)
    
    ctx.setFillStyle('#999999')
    ctx.setFontSize(14)
    ctx.fillText(`出生于 ${options.birthday}`, width / 2, 320)
    ctx.fillText(`预计退休 ${options.retirementDate}`, width / 2, 345)
    
    ctx.setFillStyle('#f0f0f0')
    ctx.fillRect(50, 380, width - 100, 12)
    
    const progressWidth = (width - 100) * (options.retirementProgress / 100)
    ctx.setFillStyle('#7BA7BC')
    ctx.fillRect(50, 380, progressWidth, 12)
    
    ctx.setFillStyle('#666666')
    ctx.setFontSize(12)
    ctx.fillText(`人生进度 ${options.lifeProgress.toFixed(1)}%`, 50, 420)
    ctx.fillText(`退休进度 ${options.retirementProgress.toFixed(1)}%`, width - 50, 420, { textAlign: 'right' })
    
    ctx.setFillStyle('#E8B4B8')
    ctx.setFontSize(14)
    ctx.setTextAlign('center')
    ctx.fillText('为退休倒数，为自由生活', width / 2, height - 40)
    
    ctx.draw(false, () => {
      setTimeout(() => {
        uni.canvasToTempFilePath({
          canvasId: 'poster-canvas',
          success: (res) => {
            resolve(res.tempFilePath)
          },
          fail: reject
        })
      }, 500)
    })
  })
}

export function savePoster(tempFilePath: string): Promise<void> {
  return new Promise((resolve, reject) => {
    uni.saveImageToPhotosAlbum({
      filePath: tempFilePath,
      success: () => {
        uni.showToast({
          title: '已保存到相册',
          icon: 'success'
        })
        resolve()
      },
      fail: (err) => {
        if (err.errMsg.includes('auth deny')) {
          uni.authorize({
            scope: 'writePhotosAlbum',
            success: () => {
              uni.saveImageToPhotosAlbum({
                filePath: tempFilePath,
                success: () => {
                  uni.showToast({
                    title: '已保存到相册',
                    icon: 'success'
                  })
                  resolve()
                },
                fail: reject
              })
            },
            fail: reject
          })
        } else {
          reject(err)
        }
      }
    })
  })
}
