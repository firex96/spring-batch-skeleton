package com.rex.batch.skeleton.config

import io.kotest.core.config.AbstractProjectConfig
import io.kotest.core.extensions.Extension
import io.kotest.core.spec.IsolationMode
import io.kotest.engine.concurrency.SpecExecutionMode
import io.kotest.extensions.spring.SpringExtension
import io.kotest.extensions.spring.SpringTestLifecycleMode

/**
 * Kotest 프로젝트 설정 (Integration Test)
 *
 * - `SpringExtension(SpringTestLifecycleMode.Root)`: 테스트 트랜잭션·`@MockkBean` 초기화를 최상위 컨테이너(`Given`·`Context`) 단위로 건다 —
 *   스펙에 `@Transactional(transactionManager = …)` 을 달면 `Given`·`When` 의 쓰기(그 매니저에 참여하는 것)도 롤백된다.
 *   이 레포는 `InstancePerLeaf` 라 말단마다 스펙과 상위 컨테이너가 다시 실행되므로, 트랜잭션·목 초기화도 말단마다 새로 걸린다.
 *   규칙은 `.claude/rules/conventions.md` 「데이터베이스」 3.
 * - Spring 빈을 생성자 파라미터로 받는 스펙은 `SpringExtension` 이 주입한다.
 */
object KotestIntegrationProjectConfig : AbstractProjectConfig() {
    override val isolationMode = IsolationMode.InstancePerLeaf

    // Kotest 6 에서 parallelism 이 제거됐다. 통합테스트는 순차 실행이어야 한다 —
    // Testcontainers 가 동시에 뜨면 컨테이너·포트가 경합한다.
    override val specExecutionMode = SpecExecutionMode.Sequential

    override val extensions: List<Extension> = listOf(
        SpringExtension(SpringTestLifecycleMode.Root),
    )
}