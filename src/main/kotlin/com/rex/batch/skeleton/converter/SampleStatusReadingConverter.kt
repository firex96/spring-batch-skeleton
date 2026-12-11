package com.rex.batch.skeleton.converter

import com.rex.batch.skeleton.enums.SampleStatus
import com.rex.batch.skeleton.enums.StringEnumUtil

class SampleStatusReadingConverter : AbstractStringEnumReadingConverter<SampleStatus>(StringEnumUtil::fromValue)