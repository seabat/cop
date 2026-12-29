package dev.seabat.cop.domain.usecase

import dev.seabat.cop.domain.model.ImageChange
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Sweets

interface SaveSweetsUseCaseContract {
    /**
     * スイーツを登録・更新し、画像を保存する。未登録の店名なら、お店も登録する
     *
     * @return 成功したらスイーツの ID
     */
    suspend operator fun invoke(sweets: Sweets, imageChange: ImageChange): RunStatus<Long>
}
